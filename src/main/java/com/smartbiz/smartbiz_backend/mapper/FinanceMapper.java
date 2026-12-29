package com.smartbiz.smartbiz_backend.mapper;

import com.smartbiz.smartbiz_backend.dto.request.FinanceRequest;
import com.smartbiz.smartbiz_backend.dto.response.FinanceResponse;
import com.smartbiz.smartbiz_backend.entity.Finance;
import org.springframework.stereotype.Component;

@Component
public class FinanceMapper {

    public FinanceResponse toResponse(Finance finance) {
        return FinanceResponse.builder()
                .id(finance.getFinanceId())
                .amount(finance.getAmount())
                .title(finance.getTitle())
                .description(finance.getDescription())
                .category(finance.getCategory())
                .date(finance.getCreatedAt())
                .build();
    }

    public void apply(FinanceRequest request, Finance finance) {
        finance.setAmount(request.getAmount());
        finance.setTitle(request.getTitle());
        finance.setCategory(request.getCategory());
        finance.setDescription(request.getDescription());
        if (request.getDate() != null) {
            finance.setCreatedAt(request.getDate().atStartOfDay());
        }
    }
}
