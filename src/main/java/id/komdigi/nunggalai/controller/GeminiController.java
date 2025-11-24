package id.komdigi.nunggalai.controller;

import id.komdigi.nunggalai.dto.ApiResponse;
import id.komdigi.nunggalai.dto.GeminiTextGenerationRequest;
import id.komdigi.nunggalai.dto.GeminiTextGenerationResponse;
import id.komdigi.nunggalai.exception.ResourceNotFoundException;
import id.komdigi.nunggalai.service.GeminiService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
@RestController
@RequestMapping("/api/v1/gemini")
public class GeminiController {

    @Autowired
    private GeminiService geminiService;

    @PostMapping("/generate-text")
    public ResponseEntity<ApiResponse<GeminiTextGenerationResponse>> generateText(@RequestBody GeminiTextGenerationRequest request) {
        try {
            GeminiTextGenerationResponse response = geminiService.generateText(request.getUserId(), request.getPrompt());
            return ResponseEntity.ok(new ApiResponse<>(true, "Text generated successfully", response));
        } catch (ResourceNotFoundException e) {
            return ResponseEntity.status(404).body(new ApiResponse<>(false, e.getMessage(), null));
        } catch (Exception e) {
            return ResponseEntity.status(500).body(new ApiResponse<>(false, "Error generating text: " + e.getMessage(), null));
        }
    }

    @GetMapping("/history")
    public ResponseEntity<ApiResponse<List<GeminiTextGenerationResponse>>> getAllTextGenerationHistory() {
        try {
            List<GeminiTextGenerationResponse> historyList = geminiService.getAllTextGenerationHistory();
            return ResponseEntity.ok(new ApiResponse<>(true, "Text generation history retrieved successfully", historyList));
        } catch (Exception e) {
            return ResponseEntity.status(500).body(new ApiResponse<>(false, "Error retrieving text generation history: " + e.getMessage(), null));
        }
    }

    @GetMapping("/history/{id}")
    public ResponseEntity<ApiResponse<GeminiTextGenerationResponse>> getTextGenerationHistoryById(@PathVariable Long id) {
        try {
            GeminiTextGenerationResponse history = geminiService.getTextGenerationHistoryById(id);
            return ResponseEntity.ok(new ApiResponse<>(true, "Text generation history retrieved successfully", history));
        } catch (ResourceNotFoundException e) {
            return ResponseEntity.status(404).body(new ApiResponse<>(false, e.getMessage(), null));
        } catch (Exception e) {
            return ResponseEntity.status(500).body(new ApiResponse<>(false, "Error retrieving text generation history: " + e.getMessage(), null));
        }
    }
}
