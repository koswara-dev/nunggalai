package id.komdigi.nunggalai.repository;

import id.komdigi.nunggalai.model.CvAnalysisResult;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface CvAnalysisResultRepository extends JpaRepository<CvAnalysisResult, Long> {
    Optional<CvAnalysisResult> findByCvDocumentId(Long cvDocumentId);
}
