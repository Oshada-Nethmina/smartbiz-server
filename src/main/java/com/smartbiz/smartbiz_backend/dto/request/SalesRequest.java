package com.smartbiz.smartbiz_backend.dto.request;

import com.smartbiz.smartbiz_backend.enums.PaymentMethod;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class SalesRequest {

    private Long customerId; // empty for a walk-in customer

    @NotNull(message = "Payment method is required")
    private PaymentMethod paymentMethod;

    private LocalDate salesDate;

    @NotNull(message = "Business is required")
    private Long businessId;

    @Valid
    @NotEmpty(message = "Add at least one product to the sale")
    private List<SalesItemRequest> items;
}
