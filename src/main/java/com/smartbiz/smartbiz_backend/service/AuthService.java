package com.smartbiz.smartbiz_backend.service;

import com.smartbiz.smartbiz_backend.dto.request.LoginRequest;
import com.smartbiz.smartbiz_backend.dto.request.RegisterRequest;
import com.smartbiz.smartbiz_backend.dto.response.AuthResponse;

public interface AuthService {
    AuthResponse login (LoginRequest loginRequest);
    AuthResponse register (RegisterRequest registerRequest);
}
