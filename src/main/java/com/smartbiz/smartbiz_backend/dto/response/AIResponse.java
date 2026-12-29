package com.smartbiz.smartbiz_backend.dto.response;

import com.smartbiz.smartbiz_backend.enums.AIRequestType;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AIResponse {
    private String result;
    private AIRequestType type;
    private LocalDateTime generatedAt;
}
