package id.komdigi.nunggalai.dto;

import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class GeminiTextGenerationRequest {
    private Long userId;
    private String prompt;
}
