package com.smartbiz.smartbiz_backend.mapper;

import com.smartbiz.smartbiz_backend.dto.response.SubscriptionResponse;
import com.smartbiz.smartbiz_backend.entity.Subscription;
import com.smartbiz.smartbiz_backend.entity.SubscriptionPlan;
import org.springframework.stereotype.Component;

@Component
public class SubscriptionMapper {

    public SubscriptionResponse toResponse(Subscription subscription) {
        SubscriptionPlan plan = subscription.getPlan();
        return SubscriptionResponse.builder()
                .subscriptionId(subscription.getSubscriptionId())
                .businessId(subscription.getBusiness().getBusinessId())
                .businessName(subscription.getBusiness().getName())
                .planId(plan.getPlanId())
                .planName(plan.getName())
                .price(plan.getPrice())
                .startDate(subscription.getStartDate())
                .endDate(subscription.getEndDate())
                .status(subscription.getStatus())
                .aiEnabled(plan.getAiEnabled())
                .advancedReports(plan.getAdvancedReports())
                .emailSupport(plan.getEmailSupport())
                .prioritySupport(plan.getPrioritySupport())
                .maxUsers(plan.getMaxUsers())
                .maxProducts(plan.getMaxProducts())
                .build();
    }
}
