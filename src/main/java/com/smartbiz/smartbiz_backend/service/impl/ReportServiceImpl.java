package com.smartbiz.smartbiz_backend.service.impl;

import com.smartbiz.smartbiz_backend.dto.response.CategoryReport;
import com.smartbiz.smartbiz_backend.dto.response.ChartDataPoint;
import com.smartbiz.smartbiz_backend.dto.response.ProfitReportResponse;
import com.smartbiz.smartbiz_backend.dto.response.ReportResponse;
import com.smartbiz.smartbiz_backend.enums.ReportPeriod;
import com.smartbiz.smartbiz_backend.repository.InvoiceItemRepo;
import com.smartbiz.smartbiz_backend.security.AccessGuard;
import com.smartbiz.smartbiz_backend.service.BusinessFiguresService;
import com.smartbiz.smartbiz_backend.service.ReportService;
import com.smartbiz.smartbiz_backend.service.SubscriptionValidationService;
import com.smartbiz.smartbiz_backend.util.PeriodUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class ReportServiceImpl implements ReportService {

    private final SubscriptionValidationService subscriptionValidationService;
    private final InvoiceItemRepo invoiceItemRepo;
    private final BusinessFiguresService businessFiguresService;
    private final AccessGuard accessGuard;

    @Override
    public ReportResponse getSalesReport(Long businessId, ReportPeriod period) {
        accessGuard.requireBusiness(businessId);
        subscriptionValidationService.validateReports(businessId);

        List<ChartDataPoint> chart = businessFiguresService.getChart(businessId, PeriodUtils.buckets(period));
        double revenue = chart.stream().mapToDouble(ChartDataPoint::getRevenue).sum();
        double expenses = chart.stream().mapToDouble(ChartDataPoint::getExpenses).sum();

        return ReportResponse.builder()
                .totalSales(revenue)
                .totalExpenses(expenses)
                .netProfit(revenue - expenses)
                .chartData(chart)
                .build();
    }

    @Override
    public ProfitReportResponse getProfitReport(Long businessId, ReportPeriod period) {
        accessGuard.requireBusiness(businessId);
        subscriptionValidationService.validateReports(businessId);

        List<PeriodUtils.Bucket> buckets = PeriodUtils.buckets(period);
        List<ChartDataPoint> chart = businessFiguresService.getChart(businessId, buckets);
        double revenue = chart.stream().mapToDouble(ChartDataPoint::getRevenue).sum();
        double expenses = chart.stream().mapToDouble(ChartDataPoint::getExpenses).sum();
        double profit = revenue - expenses;

        List<CategoryReport> categories = invoiceItemRepo
                .sumByCategory(businessId, buckets.get(0).start(), buckets.get(buckets.size() - 1).end())
                .stream()
                .map(row -> {
                    String name = (String) row[0];
                    return new CategoryReport(name == null || name.isBlank() ? "Other" : name, (Double) row[1]);
                })
                .toList();

        return ProfitReportResponse.builder()
                .revenue(revenue)
                .expenses(expenses)
                .profit(profit)
                .margin(revenue == 0 ? 0 : Math.round(profit / revenue * 1000) / 10.0)
                .chartData(categories)
                .build();
    }
}
