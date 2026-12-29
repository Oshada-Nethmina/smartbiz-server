package com.smartbiz.smartbiz_backend.dto.response;

import com.smartbiz.smartbiz_backend.enums.PaymentMethod;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class InvoiceResponse {
    private Long id;
    private Long salesId;
    private String customerName;
    private String customerEmail;
    private PaymentMethod paymentMethod;
    private Double totalAmount;
    private List<SalesItemResponse> items;
    private LocalDateTime createdAt;
}
