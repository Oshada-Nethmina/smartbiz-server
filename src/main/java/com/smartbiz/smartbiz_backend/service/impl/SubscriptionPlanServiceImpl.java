package com.smartbiz.smartbiz_backend.service.impl;

import com.smartbiz.smartbiz_backend.dto.request.SubscriptionPlanRequest;
import com.smartbiz.smartbiz_backend.dto.response.SubscriptionPlanResponse;
import com.smartbiz.smartbiz_backend.entity.SubscriptionPlan;
import com.smartbiz.smartbiz_backend.exception.DuplicateResourceException;
import com.smartbiz.smartbiz_backend.exception.ResourceNotFoundException;
import com.smartbiz.smartbiz_backend.mapper.SubscriptionPlanMapper;
import com.smartbiz.smartbiz_backend.repository.SubscriptionPlanRepo;
import com.smartbiz.smartbiz_backend.service.SubscriptionPlanService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class SubscriptionPlanServiceImpl implements SubscriptionPlanService {

    private final SubscriptionPlanRepo subscriptionPlanRepo;
    private final SubscriptionPlanMapper subscriptionPlanMapper;

    @Override
    public SubscriptionPlanResponse createPlan(SubscriptionPlanRequest request) {
        if (subscriptionPlanRepo.existsByName(request.getName())) {
            throw new DuplicateResourceException("Plan already exists");
        }
        SubscriptionPlan plan = new SubscriptionPlan();
        plan.setCreatedAt(LocalDateTime.now());
        return save(request, plan);
    }

    @Override
    public SubscriptionPlanResponse updatePlan(Long id, SubscriptionPlanRequest request) {
        return save(request, getById(id));
    }

    @Override
    public SubscriptionPlanResponse getPlan(Long id) {
        return subscriptionPlanMapper.toResponse(getById(id));
    }

    @Override
    public List<SubscriptionPlanResponse> getAllPlans() {
        return subscriptionPlanRepo.findAll().stream().map(subscriptionPlanMapper::toResponse).toList();
    }

    @Override
    public SubscriptionPlanResponse toggleStatus(Long id) {
        SubscriptionPlan plan = getById(id);
        plan.setActive(!plan.getActive());
        return subscriptionPlanMapper.toResponse(subscriptionPlanRepo.save(plan));
    }

    @Override
    public void deletePlan(Long id) {
        subscriptionPlanRepo.delete(getById(id));
    }

    private SubscriptionPlanResponse save(SubscriptionPlanRequest request, SubscriptionPlan plan) {
        subscriptionPlanMapper.apply(request, plan);
        return subscriptionPlanMapper.toResponse(subscriptionPlanRepo.save(plan));
    }

    private SubscriptionPlan getById(Long id) {
        return subscriptionPlanRepo.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Plan"));
    }
}
