package id.komdigi.nunggalai.service;

import com.google.genai.Client;
import com.google.genai.types.GenerateContentResponse;
import id.komdigi.nunggalai.dto.GeminiTextGenerationResponse;
import id.komdigi.nunggalai.exception.ResourceNotFoundException;
import id.komdigi.nunggalai.model.TextGenerationHistory;
import id.komdigi.nunggalai.model.User;
import id.komdigi.nunggalai.repository.TextGenerationHistoryRepository;
import id.komdigi.nunggalai.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class GeminiService {

    @Autowired
    private Client geminiClient;

    @Autowired
    private TextGenerationHistoryRepository historyRepository;

    @Autowired
    private UserRepository userRepository;

    @Value("${gemini.api.key}")
    private String geminiApiKey;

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
}