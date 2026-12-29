package com.smartbiz.smartbiz_backend.dto.response;

import java.util.List;

public record AIUsageResponse(long total, List<Count> byType, List<Count> daily, List<Count> topBusinesses) {
    public record Count(String name, long count) {
    }
}
