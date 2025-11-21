package id.komdigi.nunggalai.dto;

import lombok.Data;

@Data
public class CvAnalysisResultRequest {
    private Long cvDocumentId;
    private Integer atsScore;
    private Integer readabilityScore;
    private String keywordMatch;
    private String summary;
    private String suggestions;
}
