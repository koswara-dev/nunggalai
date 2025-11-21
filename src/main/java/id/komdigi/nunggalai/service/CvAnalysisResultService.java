package id.komdigi.nunggalai.service;

import id.komdigi.nunggalai.dto.CvAnalysisResultRequest;
import id.komdigi.nunggalai.dto.CvAnalysisResultResponse;
import id.komdigi.nunggalai.exception.ResourceNotFoundException;
import id.komdigi.nunggalai.model.CvAnalysisResult;
import id.komdigi.nunggalai.model.CvDocument;
import id.komdigi.nunggalai.repository.CvAnalysisResultRepository;
import id.komdigi.nunggalai.repository.CvDocumentRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class CvAnalysisResultService {

    @Autowired
    private CvAnalysisResultRepository cvAnalysisResultRepository;

    @Autowired
    private CvDocumentRepository cvDocumentRepository;

    public List<CvAnalysisResultResponse> findAllCvAnalysisResults() {
        return cvAnalysisResultRepository.findAll().stream()
                .map(this::mapCvAnalysisResultToCvAnalysisResultResponse)
                .collect(Collectors.toList());
    }

    public CvAnalysisResultResponse findCvAnalysisResultById(Long id) {
        return cvAnalysisResultRepository.findById(id)
                .map(this::mapCvAnalysisResultToCvAnalysisResultResponse)
                .orElseThrow(() -> new ResourceNotFoundException("CV Analysis Result not found with id " + id));
    }

    public CvAnalysisResultResponse findCvAnalysisResultByCvDocumentId(Long cvDocumentId) {
        return cvAnalysisResultRepository.findByCvDocumentId(cvDocumentId)
                .map(this::mapCvAnalysisResultToCvAnalysisResultResponse)
                .orElseThrow(() -> new ResourceNotFoundException("CV Analysis Result not found for CV Document with id " + cvDocumentId));
    }

    public CvAnalysisResultResponse createCvAnalysisResult(CvAnalysisResultRequest cvAnalysisResultRequest) {
        CvDocument cvDocument = cvDocumentRepository.findById(cvAnalysisResultRequest.getCvDocumentId())
                .orElseThrow(() -> new ResourceNotFoundException("CV Document not found with id " + cvAnalysisResultRequest.getCvDocumentId()));

        if (cvAnalysisResultRepository.findByCvDocumentId(cvDocument.getId()).isPresent()) {
            throw new IllegalArgumentException("CV Analysis Result already exists for CV Document with id " + cvDocument.getId());
        }

        CvAnalysisResult cvAnalysisResult = new CvAnalysisResult();
        cvAnalysisResult.setCvDocument(cvDocument);
        cvAnalysisResult.setAtsScore(cvAnalysisResultRequest.getAtsScore());
        cvAnalysisResult.setReadabilityScore(cvAnalysisResultRequest.getReadabilityScore());
        cvAnalysisResult.setKeywordMatch(cvAnalysisResultRequest.getKeywordMatch());
        cvAnalysisResult.setSummary(cvAnalysisResultRequest.getSummary());
        cvAnalysisResult.setSuggestions(cvAnalysisResultRequest.getSuggestions());
        cvAnalysisResult.setCreatedAt(LocalDateTime.now());
        cvAnalysisResult.setUpdatedAt(LocalDateTime.now());
        CvAnalysisResult savedCvAnalysisResult = cvAnalysisResultRepository.save(cvAnalysisResult);
        return mapCvAnalysisResultToCvAnalysisResultResponse(savedCvAnalysisResult);
    }

    public CvAnalysisResultResponse updateCvAnalysisResult(Long id, CvAnalysisResultRequest cvAnalysisResultRequest) {
        CvAnalysisResult cvAnalysisResult = cvAnalysisResultRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("CV Analysis Result not found with id " + id));

        CvDocument cvDocument = cvDocumentRepository.findById(cvAnalysisResultRequest.getCvDocumentId())
                .orElseThrow(() -> new ResourceNotFoundException("CV Document not found with id " + cvAnalysisResultRequest.getCvDocumentId()));

        cvAnalysisResult.setCvDocument(cvDocument);
        cvAnalysisResult.setAtsScore(cvAnalysisResultRequest.getAtsScore());
        cvAnalysisResult.setReadabilityScore(cvAnalysisResultRequest.getReadabilityScore());
        cvAnalysisResult.setKeywordMatch(cvAnalysisResultRequest.getKeywordMatch());
        cvAnalysisResult.setSummary(cvAnalysisResultRequest.getSummary());
        cvAnalysisResult.setSuggestions(cvAnalysisResultRequest.getSuggestions());
        cvAnalysisResult.setUpdatedAt(LocalDateTime.now());
        CvAnalysisResult updatedCvAnalysisResult = cvAnalysisResultRepository.save(cvAnalysisResult);
        return mapCvAnalysisResultToCvAnalysisResultResponse(updatedCvAnalysisResult);
    }

    public void deleteCvAnalysisResult(Long id) {
        if (!cvAnalysisResultRepository.existsById(id)) {
            throw new ResourceNotFoundException("CV Analysis Result not found with id " + id);
        }
        cvAnalysisResultRepository.deleteById(id);
    }

    private CvAnalysisResultResponse mapCvAnalysisResultToCvAnalysisResultResponse(CvAnalysisResult cvAnalysisResult) {
        CvAnalysisResultResponse response = new CvAnalysisResultResponse();
        response.setId(cvAnalysisResult.getId());
        response.setCvDocumentId(cvAnalysisResult.getCvDocument().getId());
        response.setAtsScore(cvAnalysisResult.getAtsScore());
        response.setReadabilityScore(cvAnalysisResult.getReadabilityScore());
        response.setKeywordMatch(cvAnalysisResult.getKeywordMatch());
        response.setSummary(cvAnalysisResult.getSummary());
        response.setSuggestions(cvAnalysisResult.getSuggestions());
        response.setCreatedAt(cvAnalysisResult.getCreatedAt());
        response.setUpdatedAt(cvAnalysisResult.getUpdatedAt());
        return response;
    }
}
