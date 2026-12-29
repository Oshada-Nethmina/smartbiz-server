package com.smartbiz.smartbiz_backend.dto.request;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class FinanceRequest {

    @NotNull(message = "Amount is required")
    @Positive(message = "Amount must be more than zero")
    private Double amount;

    private String title;
    private String category;
    private LocalDate date;

    @Size(max = 1000, message = "Description must be 1000 characters or less")
    private String description;

    @NotNull(message = "Business is required")
    private Long businessId;
}
