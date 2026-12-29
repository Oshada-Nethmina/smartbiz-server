package com.smartbiz.smartbiz_backend.service;

import com.smartbiz.smartbiz_backend.dto.request.FinanceRequest;
import com.smartbiz.smartbiz_backend.dto.response.ExpenseSummaryResponse;
import com.smartbiz.smartbiz_backend.dto.response.FinanceResponse;
import com.smartbiz.smartbiz_backend.enums.ReportPeriod;

import java.util.List;

public interface FinanceService {

    FinanceResponse saveFinance(FinanceRequest request);

    FinanceResponse updateFinance(Long financeId, FinanceRequest request);

    FinanceResponse searchFinance(Long financeId);

    void deleteFinance(Long financeId);

    List<FinanceResponse> getAllFinances();

    ExpenseSummaryResponse getExpenseSummary(Long businessId, ReportPeriod period);
}
