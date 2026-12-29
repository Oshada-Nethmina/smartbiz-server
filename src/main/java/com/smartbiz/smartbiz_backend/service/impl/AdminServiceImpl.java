package com.smartbiz.smartbiz_backend.service.impl;

import com.smartbiz.smartbiz_backend.dto.response.AIUsageResponse;
import com.smartbiz.smartbiz_backend.dto.response.ActivityLogResponse;
import com.smartbiz.smartbiz_backend.dto.response.AdminStatsResponse;
import com.smartbiz.smartbiz_backend.enums.SubscriptionStatus;
import com.smartbiz.smartbiz_backend.repository.AIRequestRepo;
import com.smartbiz.smartbiz_backend.repository.BusinessRepo;
import com.smartbiz.smartbiz_backend.repository.SubscriptionRepo;
import com.smartbiz.smartbiz_backend.repository.UserRepo;
import com.smartbiz.smartbiz_backend.service.AdminService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class AdminServiceImpl implements AdminService {

    private final BusinessRepo businessRepo;
    private final UserRepo userRepo;
    private final SubscriptionRepo subscriptionRepo;
    private final AIRequestRepo aiRequestRepo;

    @Override
    public AdminStatsResponse getStats() {
        return AdminStatsResponse.builder()
                .totalBusinesses(businessRepo.count())
                .totalUsers(userRepo.count())
                .activeSubscription(subscriptionRepo.countByStatus(SubscriptionStatus.ACTIVE))
                .aiRequests(aiRequestRepo.countByDateGreaterThanEqual(LocalDate.now().atStartOfDay()))
                .build();
    }

    @Override
    public AIUsageResponse getAiUsage() {
        LocalDate firstDay = LocalDate.now().minusDays(6);
        Map<LocalDate, Long> perDay = aiRequestRepo.findDatesSince(firstDay.atStartOfDay()).stream()
                .collect(Collectors.groupingBy(LocalDateTime::toLocalDate, Collectors.counting()));
        List<AIUsageResponse.Count> daily = firstDay.datesUntil(firstDay.plusDays(7))
                .map(d -> new AIUsageResponse.Count(d.toString(), perDay.getOrDefault(d, 0L)))
                .toList();
        return new AIUsageResponse(
                aiRequestRepo.count(),
                toCounts(aiRequestRepo.countByType()),
                daily,
                toCounts(aiRequestRepo.countByBusiness(PageRequest.of(0, 5))));
    }

    @Override
    @Transactional(readOnly = true)
    public List<ActivityLogResponse> getRecentActivity() {
        return aiRequestRepo.findTop20ByOrderByDateDesc().stream()
                .map(r -> new ActivityLogResponse(
                        r.getBusiness() != null ? r.getBusiness().getName() : null,
                        r.getType(),
                        r.getUser() != null ? r.getUser().getEmail() : null,
                        r.getDate()))
                .toList();
    }

    private List<AIUsageResponse.Count> toCounts(List<Object[]> rows) {
        return rows.stream().map(r -> new AIUsageResponse.Count(String.valueOf(r[0]), (Long) r[1])).toList();
    }
}
