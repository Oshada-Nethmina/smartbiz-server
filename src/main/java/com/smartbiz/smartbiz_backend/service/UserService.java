package com.smartbiz.smartbiz_backend.service;

import com.smartbiz.smartbiz_backend.dto.response.UserResponse;

import java.util.List;

public interface UserService {
    List<UserResponse> getAllUsers();
    List<UserResponse> getUsersByBusiness(Long businessId);
}
