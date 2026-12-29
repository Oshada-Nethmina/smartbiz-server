package com.smartbiz.smartbiz_backend.service;

import com.smartbiz.smartbiz_backend.dto.request.SubscriptionPlanRequest;
import com.smartbiz.smartbiz_backend.dto.response.SubscriptionPlanResponse;

import java.util.List;

public interface SubscriptionPlanService {

    SubscriptionPlanResponse createPlan(SubscriptionPlanRequest request);

    SubscriptionPlanResponse updatePlan(Long id, SubscriptionPlanRequest request);

    SubscriptionPlanResponse getPlan(Long id);

    List<SubscriptionPlanResponse> getAllPlans();

    SubscriptionPlanResponse toggleStatus(Long id);

    void deletePlan(Long id);
}
