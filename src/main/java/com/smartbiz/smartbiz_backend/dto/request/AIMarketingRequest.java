package com.smartbiz.smartbiz_backend.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class AIMarketingRequest {

    @NotNull(message = "Business is required")
    private Long businessId;

    @NotBlank(message = "Describe what you need")
    private String context;
}
