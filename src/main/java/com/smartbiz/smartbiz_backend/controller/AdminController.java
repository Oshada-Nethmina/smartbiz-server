package com.smartbiz.smartbiz_backend.controller;

import java.util.stream.Collectors;
import java.util.Map;
import java.util.List;
import java.time.LocalDate;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.data.domain.PageRequest;
import com.smartbiz.smartbiz_backend.enums.SubscriptionStatus;
import com.smartbiz.smartbiz_backend.dto.ActivityLogResponse;
import com.smartbiz.smartbiz_backend.dto.AIUsageResponse;
import com.smartbiz.smartbiz_backend.dto.AdminStateResponse;
import com.smartbiz.smartbiz_backend.dto.ApiResponse;
import com.smartbiz.smartbiz_backend.repository.AIRequestRepo;
import com.smartbiz.smartbiz_backend.repository.BusinessRepo;
import com.smartbiz.smartbiz_backend.repository.SubscriptionRepo;
import com.smartbiz.smartbiz_backend.repository.UserRepo;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDateTime;

@RestController
@RequestMapping("/api/v1/admin")
@RequiredArgsConstructor
public class AdminController {
    private final BusinessRepo businessRepo;
    private final UserRepo userRepo;
    private final SubscriptionRepo subscriptionRepo;
    private final AIRequestRepo aiRequestRepo;


@GetMapping("/stats")
public ResponseEntity<ApiResponse<AdminStateResponse>> getStats(){
    LocalDateTime today = java.time.LocalDateTime.now().toLocalDate().atStartOfDay();
    return ResponseEntity.ok(ApiResponse.ok(AdminStateResponse.builder()
            .totalBusinesses(businessRepo.count())
            .totalUsers(userRepo.count())
            .activeSubscription(subscriptionRepo.countByStatus(SubscriptionStatus.ACTIVE))
            .aiRequests(aiRequestRepo.countByDateGreaterThanEqual(today))
            .build()));
 }

    @GetMapping("/ai-usage")
    public ResponseEntity<ApiResponse<AIUsageResponse>> getAiUsage() {
        LocalDate firstDay = LocalDate.now().minusDays(6);
        Map<LocalDate, Long> perDay = aiRequestRepo.findDatesSince(firstDay.atStartOfDay()).stream()
                .collect(Collectors.groupingBy(LocalDateTime::toLocalDate, Collectors.counting()));
        List<AIUsageResponse.Count> daily = firstDay.datesUntil(firstDay.plusDays(7))
                .map(d -> new AIUsageResponse.Count(d.toString(), perDay.getOrDefault(d, 0L)))
                .toList();
        return ResponseEntity.ok(ApiResponse.ok(new AIUsageResponse(
                aiRequestRepo.count(),
                toCounts(aiRequestRepo.countByType()),
                daily,
                toCounts(aiRequestRepo.countByBusiness(PageRequest.of(0, 5))))));
    }

    @GetMapping("/logs")
    @Transactional(readOnly = true)
    public ResponseEntity<ApiResponse<List<ActivityLogResponse>>> getLogs() {
        return ResponseEntity.ok(ApiResponse.ok(aiRequestRepo.findTop20ByOrderByDateDesc().stream()
                .map(r -> new ActivityLogResponse(
                        r.getBusiness() != null ? r.getBusiness().getName() : null,
                        r.getType(),
                        r.getUser() != null ? r.getUser().getEmail() : null,
                        r.getDate()))
                .toList()));
    }

    private List<AIUsageResponse.Count> toCounts(List<Object[]> rows) {
        return rows.stream().map(r -> new AIUsageResponse.Count((String) r[0], (Long) r[1])).toList();
    }
}
