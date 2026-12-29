package com.smartbiz.smartbiz_backend.service.impl;

import com.smartbiz.smartbiz_backend.dto.request.SubscriptionRequest;
import com.smartbiz.smartbiz_backend.dto.response.SubscriptionResponse;
import com.smartbiz.smartbiz_backend.entity.Business;
import com.smartbiz.smartbiz_backend.entity.Subscription;
import com.smartbiz.smartbiz_backend.entity.SubscriptionPlan;
import com.smartbiz.smartbiz_backend.enums.SubscriptionStatus;
import com.smartbiz.smartbiz_backend.exception.BadRequestException;
import com.smartbiz.smartbiz_backend.exception.ResourceNotFoundException;
import com.smartbiz.smartbiz_backend.mapper.SubscriptionMapper;
import com.smartbiz.smartbiz_backend.repository.BusinessRepo;
import com.smartbiz.smartbiz_backend.repository.SubscriptionPlanRepo;
import com.smartbiz.smartbiz_backend.repository.SubscriptionRepo;
import com.smartbiz.smartbiz_backend.security.AccessGuard;
import com.smartbiz.smartbiz_backend.service.SubscriptionService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class SubscriptionServiceImpl implements SubscriptionService {

    private final SubscriptionRepo subscriptionRepo;
    private final SubscriptionPlanRepo subscriptionPlanRepo;
    private final BusinessRepo businessRepo;
    private final AccessGuard accessGuard;
    private final SubscriptionMapper subscriptionMapper;

    @Override
    public SubscriptionResponse subscribe(SubscriptionRequest request) {
        Business business = getOwnedBusiness(request.getBusinessId());
        SubscriptionPlan plan = subscriptionPlanRepo.findById(request.getPlanId())
                .orElseThrow(() -> new ResourceNotFoundException("Plan"));
        if (!Boolean.TRUE.equals(plan.getActive())) {
            throw new BadRequestException("This plan is not available");
        }

        Subscription subscription = subscriptionRepo.findByBusiness(business).orElseGet(Subscription::new);
        subscription.setBusiness(business);
        subscription.setPlan(plan);
        subscription.setStartDate(LocalDate.now());
        subscription.setEndDate(LocalDate.now().plusMonths(1));
        subscription.setStatus(SubscriptionStatus.ACTIVE);
        subscription.setCreatedAt(LocalDateTime.now());
        return subscriptionMapper.toResponse(subscriptionRepo.save(subscription));
    }

    @Override
    public SubscriptionResponse getBusinessSubscription(Long businessId) {
        return subscriptionRepo.findByBusiness(getOwnedBusiness(businessId))
                .map(subscriptionMapper::toResponse)
                .orElse(null);
    }

    @Override
    public List<SubscriptionResponse> getAllSubscriptions() {
        return subscriptionRepo.findAll().stream().map(subscriptionMapper::toResponse).toList();
    }

    @Override
    public void cancelSubscription(Long businessId) {
        Subscription subscription = subscriptionRepo.findByBusiness(getOwnedBusiness(businessId))
                .orElseThrow(() -> new ResourceNotFoundException("Subscription"));
        subscription.setStatus(SubscriptionStatus.CANCELLED);
        subscriptionRepo.save(subscription);
    }

    private Business getOwnedBusiness(Long businessId) {
        accessGuard.requireBusiness(businessId);
        return businessRepo.findById(businessId)
                .orElseThrow(() -> new ResourceNotFoundException("Business"));
    }
}
