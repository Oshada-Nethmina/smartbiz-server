package com.smartbiz.smartbiz_backend.controller;

import com.smartbiz.smartbiz_backend.dto.response.AIUsageResponse;
import com.smartbiz.smartbiz_backend.dto.response.ActivityLogResponse;
import com.smartbiz.smartbiz_backend.dto.response.AdminStatsResponse;
import com.smartbiz.smartbiz_backend.dto.response.ApiResponse;
import com.smartbiz.smartbiz_backend.service.AdminService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/v1/admin")
@RequiredArgsConstructor
public class AdminController {

    private final AdminService adminService;

    @GetMapping("/stats")
    public ResponseEntity<ApiResponse<AdminStatsResponse>> getStats() {
        return ResponseEntity.ok(ApiResponse.ok(adminService.getStats()));
    }

    @GetMapping("/ai-usage")
    public ResponseEntity<ApiResponse<AIUsageResponse>> getAiUsage() {
        return ResponseEntity.ok(ApiResponse.ok(adminService.getAiUsage()));
    }

    @GetMapping("/logs")
    public ResponseEntity<ApiResponse<List<ActivityLogResponse>>> getLogs() {
        return ResponseEntity.ok(ApiResponse.ok(adminService.getRecentActivity()));
    }
}
