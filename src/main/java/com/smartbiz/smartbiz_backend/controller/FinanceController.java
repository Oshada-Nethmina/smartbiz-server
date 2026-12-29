package com.smartbiz.smartbiz_backend.controller;

import com.smartbiz.smartbiz_backend.dto.request.FinanceRequest;
import com.smartbiz.smartbiz_backend.dto.response.ApiResponse;
import com.smartbiz.smartbiz_backend.dto.response.ExpenseSummaryResponse;
import com.smartbiz.smartbiz_backend.dto.response.FinanceResponse;
import com.smartbiz.smartbiz_backend.enums.ReportPeriod;
import com.smartbiz.smartbiz_backend.service.FinanceService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/v1/finance")
@RequiredArgsConstructor
public class FinanceController {

    private final FinanceService financeService;

    @PostMapping("/save")
    public ResponseEntity<ApiResponse<FinanceResponse>> saveFinance(@Valid @RequestBody FinanceRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(ApiResponse.ok(financeService.saveFinance(request)));
    }

    @PutMapping("/update/{financeId}")
    public ResponseEntity<ApiResponse<FinanceResponse>> updateFinance(@PathVariable Long financeId, @Valid @RequestBody FinanceRequest request) {
        return ResponseEntity.ok(ApiResponse.ok(financeService.updateFinance(financeId, request)));
    }

    @GetMapping("/search/{financeId}")
    public ResponseEntity<ApiResponse<FinanceResponse>> searchFinance(@PathVariable Long financeId) {
        return ResponseEntity.ok(ApiResponse.ok(financeService.searchFinance(financeId)));
    }

    @DeleteMapping("/delete/{financeId}")
    public ResponseEntity<Void> deleteFinance(@PathVariable Long financeId) {
        financeService.deleteFinance(financeId);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/getAll")
    public ResponseEntity<ApiResponse<List<FinanceResponse>>> getFinance() {
        return ResponseEntity.ok(ApiResponse.ok(financeService.getAllFinances()));
    }

    @GetMapping("/summary")
    public ResponseEntity<ApiResponse<ExpenseSummaryResponse>> getSummary(@RequestParam Long businessId, @RequestParam ReportPeriod period) {
        return ResponseEntity.ok(ApiResponse.ok(financeService.getExpenseSummary(businessId, period)));
    }
}
