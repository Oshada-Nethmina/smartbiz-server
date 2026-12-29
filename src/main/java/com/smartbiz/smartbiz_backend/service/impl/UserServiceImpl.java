package com.smartbiz.smartbiz_backend.service.impl;

import com.smartbiz.smartbiz_backend.dto.response.UserResponse;
import com.smartbiz.smartbiz_backend.mapper.UserMapper;
import com.smartbiz.smartbiz_backend.repository.UserRepo;
import com.smartbiz.smartbiz_backend.security.AccessGuard;
import com.smartbiz.smartbiz_backend.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class UserServiceImpl implements UserService {

    private final UserRepo userRepo;
    private final AccessGuard accessGuard;
    private final UserMapper userMapper;

    @Override
    public List<UserResponse> getAllUsers() {
        return userRepo.findAll().stream().map(userMapper::toResponse).toList();
    }

    @Override
    public List<UserResponse> getUsersByBusiness(Long businessId) {
        accessGuard.requireBusiness(businessId);
        return userRepo.findByBusinessBusinessId(businessId).stream().map(userMapper::toResponse).toList();
    }
}
