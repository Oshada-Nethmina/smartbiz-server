package com.smartbiz.smartbiz_backend.service;

import com.smartbiz.smartbiz_backend.dto.request.SalesRequest;
import com.smartbiz.smartbiz_backend.dto.response.SalesResponse;
import com.smartbiz.smartbiz_backend.dto.response.SalesSummaryResponse;
import com.smartbiz.smartbiz_backend.enums.ReportPeriod;

import java.util.List;

public interface SalesService {

    SalesResponse saveSales(SalesRequest request);

    SalesResponse updateSales(Long salesId, SalesRequest request);

    SalesResponse searchSales(Long salesId);

    void deleteSales(Long salesId);

    List<SalesResponse> getAllSales();

    SalesSummaryResponse getSalesSummary(Long businessId, ReportPeriod period);
}
