package com.smartbiz.smartbiz_backend.service.impl;

import com.smartbiz.smartbiz_backend.constants.AppConstants;
import com.smartbiz.smartbiz_backend.dto.response.BusinessResponse;
import com.smartbiz.smartbiz_backend.entity.Business;
import com.smartbiz.smartbiz_backend.entity.User;
import com.smartbiz.smartbiz_backend.exception.ResourceNotFoundException;
import com.smartbiz.smartbiz_backend.mapper.BusinessMapper;
import com.smartbiz.smartbiz_backend.repository.BusinessRepo;
import com.smartbiz.smartbiz_backend.repository.SubscriptionRepo;
import com.smartbiz.smartbiz_backend.repository.UserRepo;
import com.smartbiz.smartbiz_backend.security.AccessGuard;
import com.smartbiz.smartbiz_backend.service.BusinessService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class BusinessServiceImpl implements BusinessService {

    private final BusinessRepo businessRepo;
    private final UserRepo userRepo;
    private final SubscriptionRepo subscriptionRepo;
    private final AccessGuard accessGuard;
    private final BusinessMapper businessMapper;

    @Override
    public BusinessResponse findById(Long id) {
        accessGuard.requireBusiness(id);
        return businessRepo.findById(id)
                .map(this::toResponse)
                .orElseThrow(() -> new ResourceNotFoundException("Business"));
    }

    @Override
    public List<BusinessResponse> getAll() {
        return businessRepo.findAll().stream().map(this::toResponse).toList();
    }

    private BusinessResponse toResponse(Business business) {
        String ownerName = userRepo.findFirstByBusinessOrderByUserIdAsc(business)
                .map(User::getName)
                .orElse("-");
        String planName = subscriptionRepo.findByBusiness(business)
                .map(s -> s.getPlan().getName())
                .orElse(AppConstants.FREE_PLAN);
        return businessMapper.toResponse(business, ownerName, planName);
    }
}
