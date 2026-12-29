package com.smartbiz.smartbiz_backend.service.impl;

import com.smartbiz.smartbiz_backend.dto.ChartDataPoint;
import com.smartbiz.smartbiz_backend.security.AccessGuard;
import com.smartbiz.smartbiz_backend.dto.ExpenseSummaryResponse;
import com.smartbiz.smartbiz_backend.dto.FinanceRequest;
import com.smartbiz.smartbiz_backend.dto.FinanceResponse;
import com.smartbiz.smartbiz_backend.entity.Business;
import com.smartbiz.smartbiz_backend.entity.Finance;
import com.smartbiz.smartbiz_backend.repository.BusinessRepo;
import com.smartbiz.smartbiz_backend.repository.FinanceRepo;
import com.smartbiz.smartbiz_backend.service.FinanceService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class FinanceServiceImpl implements FinanceService {

    private final FinanceRepo financeRepo;
    private final BusinessRepo businessRepo;
    private final AccessGuard accessGuard;
    private final BusinessFigures businessFigures;

    @Override
    public FinanceResponse saveFinance(FinanceRequest financeRequest) {
        accessGuard.requireBusiness(financeRequest.getBusinessId());
        Business business = businessRepo.findById(financeRequest.getBusinessId()).orElseThrow();
        Finance save = Finance.builder()
                .amount(financeRequest.getAmount())
                .category(financeRequest.getCategory())
                .title(financeRequest.getTitle())
                .description(financeRequest.getDescription())
                .createdAt(
                        financeRequest.getDate() != null
                                ? financeRequest.getDate().atStartOfDay()
                                : LocalDateTime.now()
                )
                .business(business) // ✅ now it's valid
                .build();

        financeRepo.save(save);

        return toResponseFinance(save);
    }

    @Override
    public FinanceResponse searchFinance(Long financeId) {
        Finance search = getOwned(financeId);
        return toResponseFinance(search);
    }

    @Override
    public boolean updateFinance(Long financeId, FinanceRequest financeRequest) {
        Finance update = getOwned(financeId);
        if (financeRequest.getAmount() != null) {
            update.setAmount(financeRequest.getAmount());
            update.setTitle(financeRequest.getTitle());
            update.setCategory(financeRequest.getCategory());
            update.setDescription(financeRequest.getDescription());
            if (financeRequest.getDate() != null) {
                update.setCreatedAt(financeRequest.getDate().atStartOfDay());
            }
            financeRepo.save(update);
        }
        return true;
    }

    @Override
    public boolean deleteFinance(Long id) {
        financeRepo.delete(getOwned(id));
        return true;
    }

    @Override
    public List<FinanceResponse> getAllFinances() {
        List<Finance> allFinances = accessGuard.isAdmin()
                ? financeRepo.findAll()
                : financeRepo.findByBusiness_BusinessId(accessGuard.currentBusinessId());
        return allFinances.stream()
                .map(this::toResponseFinance)
                .toList();
    }

    @Override
    public ExpenseSummaryResponse getExpenseSummary(Long businessId, String period) {
        accessGuard.requireBusiness(businessId);
        List<ChartDataPoint> chart = businessFigures.chart(businessId, ReportPeriod.buckets(period));
        double current = chart.get(chart.size() - 1).getExpenses();
        double previous = chart.get(chart.size() - 2).getExpenses();
        return ExpenseSummaryResponse.builder()
                .totalExpenses(current)
                .change(ReportPeriod.change(current, previous))
                .chartData(chart)
                .build();
    }

    private Finance getOwned(Long financeId) {
        Finance finance = financeRepo.findById(financeId)
                .orElseThrow(() -> new RuntimeException("Expense not found"));
        accessGuard.requireBusiness(finance.getBusiness());
        return finance;
    }

    public FinanceResponse toResponseFinance (Finance finance) {
        return FinanceResponse.builder().id(finance.getFinanceId()).amount(finance.getAmount())
                .title(finance.getTitle()).description(finance.getDescription())
                .category(finance.getCategory()).date(finance.getCreatedAt()).build();
    }
}
