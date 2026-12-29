package com.smartbiz.smartbiz_backend.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class AIInsightRequest {

    @NotNull(message = "Business is required")
    private Long businessId;

    @NotBlank(message = "Enter a question")
    private String question;
}
