package id.komdigi.nunggalai.dto;

import lombok.Data;
import java.time.LocalDateTime;

@Data
public class CvDocumentResponse {
    private Long id;
    private Long userId;
    private String cvTitle;
    private String fileUrl;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}