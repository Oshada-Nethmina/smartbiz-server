package com.smartbiz.smartbiz_backend.service.impl;

import com.smartbiz.smartbiz_backend.dto.CategoryReport;
import com.smartbiz.smartbiz_backend.dto.ChartDataPoint;
import com.smartbiz.smartbiz_backend.dto.ProfitReportResponse;
import com.smartbiz.smartbiz_backend.dto.ReportResponse;
import com.smartbiz.smartbiz_backend.repository.InvoiceItemRepo;
import com.smartbiz.smartbiz_backend.security.AccessGuard;
import com.smartbiz.smartbiz_backend.service.ReportService;
import com.smartbiz.smartbiz_backend.service.SubscriptionValidationService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class ReportServiceImpl implements ReportService {

    private final SubscriptionValidationService subscriptionValidationService;
    private final InvoiceItemRepo invoiceItemRepo;
    private final BusinessFigures businessFigures;
    private final AccessGuard accessGuard;

    @Override
    public ReportResponse getSalesReport(Long businessId, String period) {
        accessGuard.requireBusiness(businessId);
        subscriptionValidationService.validateReports(businessId);

        List<ChartDataPoint> chart = businessFigures.chart(businessId, ReportPeriod.buckets(period));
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
    public ProfitReportResponse getProfitReport(Long businessId, String period) {
        accessGuard.requireBusiness(businessId);
        subscriptionValidationService.validateReports(businessId);

        List<ReportPeriod.Bucket> buckets = ReportPeriod.buckets(period);
        List<ChartDataPoint> chart = businessFigures.chart(businessId, buckets);
        double revenue = chart.stream().mapToDouble(ChartDataPoint::getRevenue).sum();
        double expenses = chart.stream().mapToDouble(ChartDataPoint::getExpenses).sum();
        double profit = revenue - expenses;

        List<CategoryReport> categories = invoiceItemRepo
                .sumByCategory(businessId, buckets.get(0).start(), buckets.get(buckets.size() - 1).end())
                .stream()
                .map(row -> {
                    String name = (String) row[0];
                    CategoryReport category = new CategoryReport();
                    category.setName(name == null || name.isBlank() ? "Other" : name);
                    category.setValue((Double) row[1]);
                    return category;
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
