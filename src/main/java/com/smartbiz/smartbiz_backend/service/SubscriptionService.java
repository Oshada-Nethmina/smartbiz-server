package com.smartbiz.smartbiz_backend.service;

import com.smartbiz.smartbiz_backend.dto.request.SubscriptionRequest;
import com.smartbiz.smartbiz_backend.dto.response.SubscriptionResponse;

import java.util.List;

public interface SubscriptionService {

    SubscriptionResponse subscribe(SubscriptionRequest request);

    SubscriptionResponse getBusinessSubscription(Long businessId);

    List<SubscriptionResponse> getAllSubscriptions();

    void cancelSubscription(Long businessId);
}
