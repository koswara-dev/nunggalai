package id.komdigi.nunggalai.controller;

import id.komdigi.nunggalai.dto.ApiResponse;
import id.komdigi.nunggalai.dto.CvDocumentRequest;
import id.komdigi.nunggalai.dto.CvDocumentResponse;
import id.komdigi.nunggalai.service.CvDocumentService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.ModelAttribute;


import java.util.List;

@RestController
@RequestMapping("/api/v1/cv-documents")
public class CvDocumentController {

    @Autowired
    private CvDocumentService cvDocumentService;

    @GetMapping
    public ResponseEntity<ApiResponse<List<CvDocumentResponse>>> getAllCvDocuments() {
        List<CvDocumentResponse> cvDocuments = cvDocumentService.findAllCvDocuments();
        return ResponseEntity.ok(new ApiResponse<>(true, "CV Documents retrieved successfully", cvDocuments));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<CvDocumentResponse>> getCvDocumentById(@PathVariable Long id) {
        CvDocumentResponse cvDocument = cvDocumentService.findCvDocumentById(id);
        return ResponseEntity.ok(new ApiResponse<>(true, "CV Document retrieved successfully", cvDocument));
    }

    @GetMapping("/user/{userId}")
    public ResponseEntity<ApiResponse<List<CvDocumentResponse>>> getCvDocumentsByUserId(@PathVariable Long userId) {
        List<CvDocumentResponse> cvDocuments = cvDocumentService.findCvDocumentsByUserId(userId);
        return ResponseEntity.ok(new ApiResponse<>(true, "CV Documents for user retrieved successfully", cvDocuments));
    }

    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<ApiResponse<CvDocumentResponse>> createCvDocument(
            @ModelAttribute @Valid CvDocumentRequest cvDocumentRequest) {
        CvDocumentResponse createdCvDocument = cvDocumentService.createCvDocument(cvDocumentRequest);
        return ResponseEntity.status(HttpStatus.CREATED).body(new ApiResponse<>(true, "CV Document created successfully", createdCvDocument));
    }

    @PutMapping(value = "/{id}", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<ApiResponse<CvDocumentResponse>> updateCvDocument(
            @PathVariable Long id,
            @ModelAttribute @Valid CvDocumentRequest cvDocumentRequest) {
        CvDocumentResponse updatedCvDocument = cvDocumentService.updateCvDocument(id, cvDocumentRequest);
        return ResponseEntity.ok(new ApiResponse<>(true, "CV Document updated successfully", updatedCvDocument));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> deleteCvDocument(@PathVariable Long id) {
        cvDocumentService.deleteCvDocument(id);
        return ResponseEntity.ok(new ApiResponse<>(true, "CV Document deleted successfully", null));
    }
}
