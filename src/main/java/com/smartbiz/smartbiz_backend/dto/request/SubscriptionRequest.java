package com.smartbiz.smartbiz_backend.dto.request;

import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class SubscriptionRequest {

    @NotNull(message = "Business is required")
    private Long businessId;

    @NotNull(message = "Plan is required")
    private Long planId;
}
