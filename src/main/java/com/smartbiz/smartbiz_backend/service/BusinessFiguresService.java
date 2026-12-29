package com.smartbiz.smartbiz_backend.service;

import com.smartbiz.smartbiz_backend.dto.response.ChartDataPoint;
import com.smartbiz.smartbiz_backend.util.PeriodUtils;

import java.util.List;

public interface BusinessFiguresService {

    List<ChartDataPoint> getChart(Long businessId, List<PeriodUtils.Bucket> buckets);
}
