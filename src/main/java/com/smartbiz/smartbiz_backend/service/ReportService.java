package com.smartbiz.smartbiz_backend.service;

import com.smartbiz.smartbiz_backend.dto.response.ProfitReportResponse;
import com.smartbiz.smartbiz_backend.dto.response.ReportResponse;
import com.smartbiz.smartbiz_backend.enums.ReportPeriod;

public interface ReportService {

    ReportResponse getSalesReport(Long businessId, ReportPeriod period);

    ProfitReportResponse getProfitReport(Long businessId, ReportPeriod period);
}
