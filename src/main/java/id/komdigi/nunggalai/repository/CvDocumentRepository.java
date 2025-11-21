package id.komdigi.nunggalai.repository;

import id.komdigi.nunggalai.model.CvDocument;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface CvDocumentRepository extends JpaRepository<CvDocument, Long> {
    List<CvDocument> findByUserId(Long userId);
}
