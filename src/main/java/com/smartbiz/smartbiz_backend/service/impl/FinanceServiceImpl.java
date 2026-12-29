package com.smartbiz.smartbiz_backend.service.impl;

import com.smartbiz.smartbiz_backend.dto.request.FinanceRequest;
import com.smartbiz.smartbiz_backend.dto.response.ChartDataPoint;
import com.smartbiz.smartbiz_backend.dto.response.ExpenseSummaryResponse;
import com.smartbiz.smartbiz_backend.dto.response.FinanceResponse;
import com.smartbiz.smartbiz_backend.entity.Finance;
import com.smartbiz.smartbiz_backend.enums.ReportPeriod;
import com.smartbiz.smartbiz_backend.exception.ResourceNotFoundException;
import com.smartbiz.smartbiz_backend.mapper.FinanceMapper;
import com.smartbiz.smartbiz_backend.repository.BusinessRepo;
import com.smartbiz.smartbiz_backend.repository.FinanceRepo;
import com.smartbiz.smartbiz_backend.security.AccessGuard;
import com.smartbiz.smartbiz_backend.service.BusinessFiguresService;
import com.smartbiz.smartbiz_backend.service.FinanceService;
import com.smartbiz.smartbiz_backend.util.PeriodUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class FinanceServiceImpl implements FinanceService {

    private final FinanceRepo financeRepo;
    private final BusinessRepo businessRepo;
    private final AccessGuard accessGuard;
    private final BusinessFiguresService businessFiguresService;
    private final FinanceMapper financeMapper;

    @Override
    public FinanceResponse saveFinance(FinanceRequest request) {
        accessGuard.requireBusiness(request.getBusinessId());
        Finance finance = new Finance();
        finance.setBusiness(businessRepo.findById(request.getBusinessId())
                .orElseThrow(() -> new ResourceNotFoundException("Business")));
        finance.setCreatedAt(LocalDateTime.now()); // replaced by the request's date when it has one
        financeMapper.apply(request, finance);
        return financeMapper.toResponse(financeRepo.save(finance));
    }

    @Override
    public FinanceResponse updateFinance(Long financeId, FinanceRequest request) {
        Finance finance = getOwned(financeId);
        financeMapper.apply(request, finance);
        return financeMapper.toResponse(financeRepo.save(finance));
    }

    @Override
    public FinanceResponse searchFinance(Long financeId) {
        return financeMapper.toResponse(getOwned(financeId));
    }

    @Override
    public void deleteFinance(Long financeId) {
        financeRepo.delete(getOwned(financeId));
    }

    @Override
    public List<FinanceResponse> getAllFinances() {
        List<Finance> finances = accessGuard.isAdmin()
                ? financeRepo.findAll()
                : financeRepo.findByBusiness_BusinessId(accessGuard.currentBusinessId());
        return finances.stream().map(financeMapper::toResponse).toList();
    }

    @Override
    public ExpenseSummaryResponse getExpenseSummary(Long businessId, ReportPeriod period) {
        accessGuard.requireBusiness(businessId);
        List<ChartDataPoint> chart = businessFiguresService.getChart(businessId, PeriodUtils.buckets(period));
        double current = chart.get(chart.size() - 1).getExpenses();
        double previous = chart.get(chart.size() - 2).getExpenses();
        return ExpenseSummaryResponse.builder()
                .totalExpenses(current)
                .change(PeriodUtils.percentChange(current, previous))
                .chartData(chart)
                .build();
    }

    private Finance getOwned(Long financeId) {
        Finance finance = financeRepo.findById(financeId)
                .orElseThrow(() -> new ResourceNotFoundException("Expense"));
        accessGuard.requireBusiness(finance.getBusiness());
        return finance;
    }
}
