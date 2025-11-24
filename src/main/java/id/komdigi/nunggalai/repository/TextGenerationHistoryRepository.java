package id.komdigi.nunggalai.repository;

import id.komdigi.nunggalai.model.TextGenerationHistory;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface TextGenerationHistoryRepository extends JpaRepository<TextGenerationHistory, Long> {
}
