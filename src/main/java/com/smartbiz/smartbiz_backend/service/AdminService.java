package com.smartbiz.smartbiz_backend.service;

import com.smartbiz.smartbiz_backend.dto.response.AIUsageResponse;
import com.smartbiz.smartbiz_backend.dto.response.ActivityLogResponse;
import com.smartbiz.smartbiz_backend.dto.response.AdminStatsResponse;

import java.util.List;

public interface AdminService {

    AdminStatsResponse getStats();

    AIUsageResponse getAiUsage();

    List<ActivityLogResponse> getRecentActivity();
}
