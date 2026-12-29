package com.smartbiz.smartbiz_backend.service.impl;

import com.smartbiz.smartbiz_backend.dto.response.ChartDataPoint;
import com.smartbiz.smartbiz_backend.repository.FinanceRepo;
import com.smartbiz.smartbiz_backend.repository.SalesRepo;
import com.smartbiz.smartbiz_backend.service.BusinessFiguresService;
import com.smartbiz.smartbiz_backend.util.PeriodUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class BusinessFiguresServiceImpl implements BusinessFiguresService {

    private final SalesRepo salesRepo;
    private final FinanceRepo financeRepo;

    @Override
    public List<ChartDataPoint> getChart(Long businessId, List<PeriodUtils.Bucket> buckets) {
        return buckets.stream()
                .map(b -> ChartDataPoint.builder()
                        .label(b.label())
                        .revenue(orZero(salesRepo.sumTotalByBusinessIdAndDateBetween(businessId, b.start(), b.end())))
                        .expenses(orZero(financeRepo.sumByBusinessIdAndDateBetween(businessId, b.start(), b.end())))
                        .build())
                .toList();
    }

    private double orZero(Double value) {
        return value != null ? value : 0;
    }
}
