package com.smartbiz.smartbiz_backend.mapper;

import com.smartbiz.smartbiz_backend.dto.request.SubscriptionPlanRequest;
import com.smartbiz.smartbiz_backend.dto.response.SubscriptionPlanResponse;
import com.smartbiz.smartbiz_backend.entity.SubscriptionPlan;
import org.springframework.stereotype.Component;

@Component
public class SubscriptionPlanMapper {

    public SubscriptionPlanResponse toResponse(SubscriptionPlan plan) {
        return SubscriptionPlanResponse.builder()
                .planId(plan.getPlanId())
                .name(plan.getName())
                .price(plan.getPrice())
                .maxUsers(plan.getMaxUsers())
                .maxProducts(plan.getMaxProducts())
                .aiEnabled(plan.getAiEnabled())
                .advancedReports(plan.getAdvancedReports())
                .emailSupport(plan.getEmailSupport())
                .prioritySupport(plan.getPrioritySupport())
                .active(plan.getActive())
                .description(plan.getDescription())
                .build();
    }

    public void apply(SubscriptionPlanRequest request, SubscriptionPlan plan) {
        plan.setName(request.getName());
        plan.setPrice(request.getPrice());
        plan.setMaxUsers(request.getMaxUsers());
        plan.setMaxProducts(request.getMaxProducts());
        plan.setAiEnabled(Boolean.TRUE.equals(request.getAiEnabled()));
        plan.setAdvancedReports(Boolean.TRUE.equals(request.getAdvancedReports()));
        plan.setEmailSupport(Boolean.TRUE.equals(request.getEmailSupport()));
        plan.setPrioritySupport(Boolean.TRUE.equals(request.getPrioritySupport()));
        plan.setActive(!Boolean.FALSE.equals(request.getActive()));
        plan.setDescription(request.getDescription());
    }
}
