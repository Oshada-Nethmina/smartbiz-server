package com.smartbiz.smartbiz_backend.controller;

import com.smartbiz.smartbiz_backend.dto.request.SalesRequest;
import com.smartbiz.smartbiz_backend.dto.response.ApiResponse;
import com.smartbiz.smartbiz_backend.dto.response.SalesResponse;
import com.smartbiz.smartbiz_backend.dto.response.SalesSummaryResponse;
import com.smartbiz.smartbiz_backend.enums.ReportPeriod;
import com.smartbiz.smartbiz_backend.service.SalesService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/v1/sales")
@RequiredArgsConstructor
public class SalesController {

    private final SalesService salesService;

    @PostMapping("/save")
    public ResponseEntity<ApiResponse<SalesResponse>> saveSales(@Valid @RequestBody SalesRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(ApiResponse.ok(salesService.saveSales(request)));
    }

    @GetMapping("/search/{salesId}")
    public ResponseEntity<ApiResponse<SalesResponse>> searchSales(@PathVariable Long salesId) {
        return ResponseEntity.ok(ApiResponse.ok(salesService.searchSales(salesId)));
    }

    @DeleteMapping("/delete/{salesId}")
    public ResponseEntity<Void> deleteSales(@PathVariable Long salesId) {
        salesService.deleteSales(salesId);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/summary")
    public ResponseEntity<ApiResponse<SalesSummaryResponse>> getSummary(@RequestParam Long businessId, @RequestParam ReportPeriod period) {
        return ResponseEntity.ok(ApiResponse.ok(salesService.getSalesSummary(businessId, period)));
    }

    @GetMapping("/getAll")
    public ResponseEntity<ApiResponse<List<SalesResponse>>> getAllSales() {
        return ResponseEntity.ok(ApiResponse.ok(salesService.getAllSales()));
    }
}
