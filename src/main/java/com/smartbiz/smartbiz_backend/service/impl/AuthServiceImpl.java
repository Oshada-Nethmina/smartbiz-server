package com.smartbiz.smartbiz_backend.service.impl;

import com.smartbiz.smartbiz_backend.constants.AppConstants;
import com.smartbiz.smartbiz_backend.dto.request.LoginRequest;
import com.smartbiz.smartbiz_backend.dto.request.RegisterRequest;
import com.smartbiz.smartbiz_backend.dto.response.AuthResponse;
import com.smartbiz.smartbiz_backend.dto.response.UserResponse;
import com.smartbiz.smartbiz_backend.entity.Admin;
import com.smartbiz.smartbiz_backend.entity.Business;
import com.smartbiz.smartbiz_backend.entity.Subscription;
import com.smartbiz.smartbiz_backend.entity.SubscriptionPlan;
import com.smartbiz.smartbiz_backend.entity.User;
import com.smartbiz.smartbiz_backend.enums.SubscriptionStatus;
import com.smartbiz.smartbiz_backend.enums.UserRole;
import com.smartbiz.smartbiz_backend.exception.BadRequestException;
import com.smartbiz.smartbiz_backend.exception.DuplicateResourceException;
import com.smartbiz.smartbiz_backend.exception.InvalidCredentialsException;
import com.smartbiz.smartbiz_backend.exception.ResourceNotFoundException;
import com.smartbiz.smartbiz_backend.mapper.UserMapper;
import com.smartbiz.smartbiz_backend.repository.AdminRepo;
import com.smartbiz.smartbiz_backend.repository.BusinessRepo;
import com.smartbiz.smartbiz_backend.repository.SubscriptionPlanRepo;
import com.smartbiz.smartbiz_backend.repository.SubscriptionRepo;
import com.smartbiz.smartbiz_backend.repository.UserRepo;
import com.smartbiz.smartbiz_backend.security.JwtUtils;
import com.smartbiz.smartbiz_backend.service.AuthService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class AuthServiceImpl implements AuthService {

    private final UserRepo userRepo;
    private final AdminRepo adminRepo;
    private final BusinessRepo businessRepo;
    private final SubscriptionRepo subscriptionRepo;
    private final SubscriptionPlanRepo subscriptionPlanRepo;
    private final PasswordEncoder passwordEncoder;
    private final JwtUtils jwtUtils;
    private final UserMapper userMapper;

    @Override
    public AuthResponse login(LoginRequest request) {
        Optional<Admin> admin = adminRepo.findByEmail(request.getEmail());
        if (admin.isPresent()) {
            checkPassword(request.getPassword(), admin.get().getPassword());
            return signIn(userMapper.toResponse(admin.get()));
        }

        User user = userRepo.findByEmail(request.getEmail()).orElseThrow(InvalidCredentialsException::new);
        checkPassword(request.getPassword(), user.getPassword());
        return signIn(userMapper.toResponse(user));
    }

    @Override
    @Transactional
    public AuthResponse register(RegisterRequest request) {
        if (adminRepo.existsByEmail(request.getEmail()) || userRepo.existsByEmail(request.getEmail())) {
            throw new DuplicateResourceException("Email already exists");
        }
        return signIn(request.getRole() == UserRole.ADMIN ? registerAdmin(request) : registerOwner(request));
    }

    private UserResponse registerAdmin(RegisterRequest request) {
        return userMapper.toResponse(adminRepo.save(Admin.builder()
                .name(request.getName())
                .email(request.getEmail())
                .password(passwordEncoder.encode(request.getPassword()))
                .phone(request.getPhone())
                .build()));
    }

    private UserResponse registerOwner(RegisterRequest request) {
        if (request.getBusinessName() == null || request.getBusinessName().isBlank()) {
            throw new BadRequestException("Business name is required");
        }

        Business business = businessRepo.save(Business.builder()
                .name(request.getBusinessName())
                .address(request.getBusinessAddress())
                .build());

        SubscriptionPlan freePlan = subscriptionPlanRepo.findByName(AppConstants.FREE_PLAN)
                .orElseThrow(() -> new ResourceNotFoundException("Free subscription plan"));
        subscriptionRepo.save(Subscription.builder()
                .business(business)
                .plan(freePlan)
                .status(SubscriptionStatus.ACTIVE)
                .startDate(LocalDate.now())
                .endDate(LocalDate.now().plusMonths(1))
                .createdAt(LocalDateTime.now())
                .build());

        return userMapper.toResponse(userRepo.save(User.builder()
                .name(request.getName())
                .email(request.getEmail())
                .password(passwordEncoder.encode(request.getPassword()))
                .role(UserRole.OWNER)
                .business(business)
                .build()));
    }

    private void checkPassword(String given, String stored) {
        if (!passwordEncoder.matches(given, stored)) {
            throw new InvalidCredentialsException();
        }
    }

    private AuthResponse signIn(UserResponse user) {
        return new AuthResponse(jwtUtils.generateToken(user.getEmail()), user);
    }
}
