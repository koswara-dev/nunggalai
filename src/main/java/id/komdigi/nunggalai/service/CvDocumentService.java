package id.komdigi.nunggalai.service;

import id.komdigi.nunggalai.dto.CvDocumentRequest;
import id.komdigi.nunggalai.dto.CvDocumentResponse;
import id.komdigi.nunggalai.exception.ResourceNotFoundException;
import id.komdigi.nunggalai.model.CvDocument;
import id.komdigi.nunggalai.model.User;
import id.komdigi.nunggalai.repository.CvDocumentRepository;
import id.komdigi.nunggalai.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class CvDocumentService {

    @Autowired
    private CvDocumentRepository cvDocumentRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private FileStorageService fileStorageService;

    public List<CvDocumentResponse> findAllCvDocuments() {
        return cvDocumentRepository.findAll().stream()
                .map(this::mapCvDocumentToCvDocumentResponse)
                .collect(Collectors.toList());
    }

    public CvDocumentResponse findCvDocumentById(Long id) {
        return cvDocumentRepository.findById(id)
                .map(this::mapCvDocumentToCvDocumentResponse)
                .orElseThrow(() -> new ResourceNotFoundException("CV Document not found with id " + id));
    }

    public List<CvDocumentResponse> findCvDocumentsByUserId(Long userId) {
        return cvDocumentRepository.findByUserId(userId).stream()
                .map(this::mapCvDocumentToCvDocumentResponse)
                .collect(Collectors.toList());
    }

    public CvDocumentResponse createCvDocument(CvDocumentRequest cvDocumentRequest) {
        User user = userRepository.findById(cvDocumentRequest.getUserId())
                .orElseThrow(() -> new ResourceNotFoundException("User not found with id " + cvDocumentRequest.getUserId()));

        String fileUrl = fileStorageService.storeFile(cvDocumentRequest.getDocument());

        CvDocument cvDocument = new CvDocument();
        cvDocument.setUser(user);
        cvDocument.setCvTitle(cvDocumentRequest.getCvTitle());
        cvDocument.setFileUrl(fileUrl);
        cvDocument.setCreatedAt(LocalDateTime.now());
        cvDocument.setUpdatedAt(LocalDateTime.now());
        CvDocument savedCvDocument = cvDocumentRepository.save(cvDocument);
        return mapCvDocumentToCvDocumentResponse(savedCvDocument);
    }

    public CvDocumentResponse updateCvDocument(Long id, CvDocumentRequest cvDocumentRequest) {
        CvDocument cvDocument = cvDocumentRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("CV Document not found with id " + id));

        User user = userRepository.findById(cvDocumentRequest.getUserId())
                .orElseThrow(() -> new ResourceNotFoundException("User not found with id " + cvDocumentRequest.getUserId()));

        cvDocument.setUser(user);
        cvDocument.setCvTitle(cvDocumentRequest.getCvTitle());
        if (cvDocumentRequest.getDocument() != null && !cvDocumentRequest.getDocument().isEmpty()) {
            String fileUrl = fileStorageService.storeFile(cvDocumentRequest.getDocument());
            cvDocument.setFileUrl(fileUrl);
        }
        cvDocument.setUpdatedAt(LocalDateTime.now());
        CvDocument updatedCvDocument = cvDocumentRepository.save(cvDocument);
        return mapCvDocumentToCvDocumentResponse(updatedCvDocument);
    }

    public void deleteCvDocument(Long id) {
        if (!cvDocumentRepository.existsById(id)) {
            throw new ResourceNotFoundException("CV Document not found with id " + id);
        }
        cvDocumentRepository.deleteById(id);
    }

    private CvDocumentResponse mapCvDocumentToCvDocumentResponse(CvDocument cvDocument) {
        CvDocumentResponse response = new CvDocumentResponse();
        response.setId(cvDocument.getId());
        response.setUserId(cvDocument.getUser().getId());
        response.setCvTitle(cvDocument.getCvTitle());
        response.setFileUrl(cvDocument.getFileUrl());
        response.setCreatedAt(cvDocument.getCreatedAt());
        response.setUpdatedAt(cvDocument.getUpdatedAt());
        return response;
    }
}
