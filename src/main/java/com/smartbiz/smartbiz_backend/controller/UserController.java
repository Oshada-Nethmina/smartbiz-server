package com.smartbiz.smartbiz_backend.controller;

import com.smartbiz.smartbiz_backend.dto.response.ApiResponse;
import com.smartbiz.smartbiz_backend.dto.response.UserResponse;
import com.smartbiz.smartbiz_backend.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/v1/users")
@RequiredArgsConstructor
public class UserController {
    private final UserService userService;

    // Admin - Get all users
    @GetMapping("/getAll")
    public ResponseEntity<ApiResponse<List<UserResponse>>> getAllUsers() {

        return ResponseEntity.ok(
                ApiResponse.ok(userService.getAllUsers())
        );
    }

    // Business Owner - Get users in one business
    @GetMapping
    public ResponseEntity<ApiResponse<List<UserResponse>>> getUsersByBusiness(
            @RequestParam Long businessId) {

        return ResponseEntity.ok(
                ApiResponse.ok(
                        userService.getUsersByBusiness(businessId)
                )
        );
    }
}
