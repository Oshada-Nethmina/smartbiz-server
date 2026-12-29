package com.smartbiz.smartbiz_backend.service.impl;

import com.smartbiz.smartbiz_backend.security.AccessGuard;
import com.smartbiz.smartbiz_backend.dto.BusinessResponse;
import com.smartbiz.smartbiz_backend.entity.Business;
import com.smartbiz.smartbiz_backend.entity.User;
import com.smartbiz.smartbiz_backend.repository.BusinessRepo;
import com.smartbiz.smartbiz_backend.repository.SubscriptionRepo;
import com.smartbiz.smartbiz_backend.repository.UserRepo;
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

    @Override
    public BusinessResponse findById(Long id) {
        accessGuard.requireBusiness(id);
        Business business = businessRepo.findById(id)
                .orElseThrow(() -> new RuntimeException("Business not found"));

        return BusinessResponse.builder()
                .id(business.getBusinessId())
                .name(business.getName())
                .address(business.getAddress())
                .phone(business.getPhone())
                .email(business.getEmail())
                .createdAt(business.getCreatedAt())
                .ownerName(
                        userRepo.findFirstByBusinessOrderByUserIdAsc(business)
                                .map(User::getName)
                                .orElse("-")
                )
                .subscriptionPlan(
                        subscriptionRepo.findByBusiness(business)
                                .map(s -> s.getPlan().getName())
                                .orElse("Free")
                )
                .build();

    }

    @Override
    public List<BusinessResponse> getAll() {
        return businessRepo.findAll()
                .stream()
                .map(business -> {

                    String ownerName = userRepo
                            .findFirstByBusinessOrderByUserIdAsc(business)
                            .map(user -> user.getName())
                            .orElse("-");

                    String plan = subscriptionRepo
                            .findByBusiness(business)
                            .map(subscription -> subscription.getPlan().getName())
                            .orElse("Free");

                    return BusinessResponse.builder()
                            .id(business.getBusinessId())
                            .name(business.getName())
                            .address(business.getAddress())
                            .phone(business.getPhone())
                            .email(business.getEmail())
                            .createdAt(business.getCreatedAt())
                            .ownerName(ownerName)
                            .subscriptionPlan(plan)
                            .build();
                })
                .toList();
    }
}
