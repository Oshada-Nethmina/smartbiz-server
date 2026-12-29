package com.smartbiz.smartbiz_backend.dto.response;

import com.smartbiz.smartbiz_backend.enums.AIRequestType;

import java.time.LocalDateTime;

public record ActivityLogResponse(String business, AIRequestType action, String user, LocalDateTime time) {
}
