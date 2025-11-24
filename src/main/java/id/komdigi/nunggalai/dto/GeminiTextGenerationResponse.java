package id.komdigi.nunggalai.dto;

import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class GeminiTextGenerationResponse {
    private Long id;
    private Long userId;
    private String userFullName;
    private String prompt;
    private String response;
    private LocalDateTime createdAt;
}
