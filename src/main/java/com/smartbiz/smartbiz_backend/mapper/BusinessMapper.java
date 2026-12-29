package com.smartbiz.smartbiz_backend.mapper;

import com.smartbiz.smartbiz_backend.dto.response.BusinessResponse;
import com.smartbiz.smartbiz_backend.entity.Business;
import org.springframework.stereotype.Component;

@Component
public class BusinessMapper {

    public BusinessResponse toResponse(Business business, String ownerName, String planName) {
        return BusinessResponse.builder()
                .id(business.getBusinessId())
                .name(business.getName())
                .address(business.getAddress())
                .phone(business.getPhone())
                .email(business.getEmail())
                .createdAt(business.getCreatedAt())
                .ownerName(ownerName)
                .subscriptionPlan(planName)
                .build();
    }
}
