package id.komdigi.nunggalai.dto;

import lombok.Data;
import java.time.LocalDateTime;

@Data
public class CvAnalysisResultResponse {
    private Long id;
    private Long cvDocumentId;
    private Integer atsScore;
    private Integer readabilityScore;
    private String keywordMatch;
    private String summary;
    private String suggestions;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
