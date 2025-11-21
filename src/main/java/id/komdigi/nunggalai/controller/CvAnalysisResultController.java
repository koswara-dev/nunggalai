package id.komdigi.nunggalai.controller;

import id.komdigi.nunggalai.dto.ApiResponse;
import id.komdigi.nunggalai.dto.CvAnalysisResultRequest;
import id.komdigi.nunggalai.dto.CvAnalysisResultResponse;
import id.komdigi.nunggalai.service.CvAnalysisResultService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/cv-analysis-results")
public class CvAnalysisResultController {

    @Autowired
    private CvAnalysisResultService cvAnalysisResultService;

    @GetMapping
    public ResponseEntity<ApiResponse<List<CvAnalysisResultResponse>>> getAllCvAnalysisResults() {
        List<CvAnalysisResultResponse> results = cvAnalysisResultService.findAllCvAnalysisResults();
        return ResponseEntity.ok(new ApiResponse<>(true, "CV Analysis Results retrieved successfully", results));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<CvAnalysisResultResponse>> getCvAnalysisResultById(@PathVariable Long id) {
        CvAnalysisResultResponse result = cvAnalysisResultService.findCvAnalysisResultById(id);
        return ResponseEntity.ok(new ApiResponse<>(true, "CV Analysis Result retrieved successfully", result));
    }

    @GetMapping("/cv-document/{cvDocumentId}")
    public ResponseEntity<ApiResponse<CvAnalysisResultResponse>> getCvAnalysisResultByCvDocumentId(@PathVariable Long cvDocumentId) {
        CvAnalysisResultResponse result = cvAnalysisResultService.findCvAnalysisResultByCvDocumentId(cvDocumentId);
        return ResponseEntity.ok(new ApiResponse<>(true, "CV Analysis Result for CV Document retrieved successfully", result));
    }

    @PostMapping
    public ResponseEntity<ApiResponse<CvAnalysisResultResponse>> createCvAnalysisResult(@RequestBody CvAnalysisResultRequest cvAnalysisResultRequest) {
        CvAnalysisResultResponse createdResult = cvAnalysisResultService.createCvAnalysisResult(cvAnalysisResultRequest);
        return ResponseEntity.status(HttpStatus.CREATED).body(new ApiResponse<>(true, "CV Analysis Result created successfully", createdResult));
    }

    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<CvAnalysisResultResponse>> updateCvAnalysisResult(@PathVariable Long id, @RequestBody CvAnalysisResultRequest cvAnalysisResultRequest) {
        CvAnalysisResultResponse updatedResult = cvAnalysisResultService.updateCvAnalysisResult(id, cvAnalysisResultRequest);
        return ResponseEntity.ok(new ApiResponse<>(true, "CV Analysis Result updated successfully", updatedResult));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> deleteCvAnalysisResult(@PathVariable Long id) {
        cvAnalysisResultService.deleteCvAnalysisResult(id);
        return ResponseEntity.ok(new ApiResponse<>(true, "CV Analysis Result deleted successfully", null));
    }
}
