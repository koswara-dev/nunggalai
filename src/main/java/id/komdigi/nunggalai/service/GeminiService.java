package id.komdigi.nunggalai.service;

import com.google.genai.Client;
import com.google.genai.types.Blob; // Re-adding Blob for inlineData
import com.google.genai.types.Content;
import com.google.genai.types.GenerateContentResponse;
import com.google.genai.types.Part;

import id.komdigi.nunggalai.dto.CvDocumentRequest;
import id.komdigi.nunggalai.dto.GeminiTextGenerationResponse;
import id.komdigi.nunggalai.exception.ResourceNotFoundException;
import id.komdigi.nunggalai.model.TextGenerationHistory;
import id.komdigi.nunggalai.model.User;
import id.komdigi.nunggalai.repository.TextGenerationHistoryRepository;
import id.komdigi.nunggalai.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.List;

@Service
public class GeminiService {

    @Autowired
    private Client geminiClient;

    @Autowired
    private TextGenerationHistoryRepository historyRepository;

    @Autowired
    private UserRepository userRepository;

    public GeminiTextGenerationResponse generateText(Long userId, String prompt) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with id " + userId));

        GenerateContentResponse response =
            geminiClient.models.generateContent(
                "gemini-2.5-flash", // Use a suitable model, gemini-2.5-flash or gemini-1.5-pro are good choices
                prompt,
                null); // No safety settings or other options for now

        String generatedText = response.text();

        TextGenerationHistory history = new TextGenerationHistory();
        history.setUser(user);
        history.setPrompt(prompt);
        history.setResponse(generatedText);
        historyRepository.save(history);

        return new GeminiTextGenerationResponse(
                history.getId(),
                user.getId(),
                user.getFullName(), // Assuming User model has getFullName()
                history.getPrompt(),
                history.getResponse(),
                history.getCreatedAt()
        );
    }

    public List<GeminiTextGenerationResponse> getAllTextGenerationHistory() {
        List<TextGenerationHistory> histories = historyRepository.findAll();
        return histories.stream().map(history -> new GeminiTextGenerationResponse(
                history.getId(),
                history.getUser().getId(),
                history.getUser().getFullName(),
                history.getPrompt(),
                history.getResponse(),
                history.getCreatedAt()
        )).toList();
    }

    public GeminiTextGenerationResponse getTextGenerationHistoryById(Long id) {
        TextGenerationHistory history = historyRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Text generation history not found with id " + id));
        return new GeminiTextGenerationResponse(
                history.getId(),
                history.getUser().getId(),
                history.getUser().getFullName(),
                history.getPrompt(),
                history.getResponse(),
                history.getCreatedAt()
        );
    }

    public CvDocumentRequest generateTextFromFile(CvDocumentRequest request) throws IOException {
        Long userId = request.getUserId();
        String cvTitle = request.getCvTitle();
        MultipartFile document = request.getDocument();

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with id " + userId));

        String modelName = "gemini-2.5-flash"; // Or another suitable model for multimodal input

        try {
            // Read the file content from MultipartFile
            byte[] fileBytes = document.getBytes();

            Part documentPart = Part.builder()
                    .inlineData(Blob.builder()
                            .data(fileBytes)
                            .mimeType("application/pdf")
                            .build())
                    .build();

            // Create the Text Prompt Part
            String promptText = String.format("""
                    Extract the following information from the provided CV document and present it in JSON format.
                    Additionally, analyze the CV's relevance to the job title "%s" and provide recommendations.

                    The JSON output should have the following structure use bahasa Indonesia:
                    {
                      "extracted_data": {
                        // Key information from the CV like name, contact, experience, education, skills, etc.
                        "name": "...",
                        "contact": { "email": "...", "phone": "..." },
                        "experience": [ { "title": "...", "company": "...", "years": "..." } ],
                        "education": [ { "degree": "...", "institution": "...", "years": "..." } ],
                        "skills": [ "skill1", "skill2" ]
                      },
                      "analysis": {
                        "relevance_to_cv_title": "...", // Analysis based on "%s"
                        "strengths": [ "...", "..." ],
                        "weaknesses": [ "...", "..." ]
                      },
                      "recommendations": [
                        // Suggestions for improvement or next steps
                        "...",
                        "..."
                      ]
                    }
                    """, cvTitle, cvTitle); // Pass cvTitle twice for prompt formatting
            Part textPart = Part.builder()
                    .text(promptText)
                    .build();

            // Combine Parts into Content and Generate
            Content content = Content.builder()
                    .parts(List.of(textPart, documentPart))
                    .build();

            GenerateContentResponse response = geminiClient.models.generateContent(
                    modelName,
                    List.of(content), // Pass List<Content> directly
                    null // No safety settings or other options for now (GenerateContentConfig)
            );

            String responseText = response.text();

            // Save history
            TextGenerationHistory history = new TextGenerationHistory();
            history.setUser(user);
            history.setPrompt(promptText);
            history.setResponse(responseText);
            historyRepository.save(history);

            // For simplicity, returning the input request.
            // In a real application, you might return a CvDocumentResponse with more processed data.
            return request;

        } catch (IOException e) {
            System.err.println("Error reading file: " + e.getMessage());
            e.printStackTrace();
            throw new IOException("Failed to read document file.", e);
        } catch (Exception e) {
            System.err.println("Error generating content: " + e.getMessage());
            e.printStackTrace();
            throw new RuntimeException("Failed to generate content from document.", e);
        }
    }
}
