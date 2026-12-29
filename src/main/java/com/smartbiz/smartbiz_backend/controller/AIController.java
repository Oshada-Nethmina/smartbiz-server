package com.smartbiz.smartbiz_backend.controller;

import com.smartbiz.smartbiz_backend.dto.request.AIEmailRequest;
import com.smartbiz.smartbiz_backend.dto.request.AIInsightRequest;
import com.smartbiz.smartbiz_backend.dto.request.AIMarketingRequest;
import com.smartbiz.smartbiz_backend.dto.response.AIResponse;
import com.smartbiz.smartbiz_backend.dto.response.ApiResponse;
import com.smartbiz.smartbiz_backend.service.AIService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/ai")
@RequiredArgsConstructor
public class AIController {

    private final AIService aiService;

    @PostMapping("/insight")
    public ResponseEntity<ApiResponse<AIResponse>> businessInsight(@Valid @RequestBody AIInsightRequest request) {
        return ResponseEntity.ok(ApiResponse.ok(aiService.businessInsight(request.getBusinessId(), request.getQuestion())));
    }

    @PostMapping("/email")
    public ResponseEntity<ApiResponse<AIResponse>> generateEmail(@Valid @RequestBody AIEmailRequest request) {
        return ResponseEntity.ok(ApiResponse.ok(aiService.generateEmail(request.getBusinessId(), request.getContext())));
    }

    @PostMapping("/marketing")
    public ResponseEntity<ApiResponse<AIResponse>> generateMarketingPost(@Valid @RequestBody AIMarketingRequest request) {
        return ResponseEntity.ok(ApiResponse.ok(aiService.generateMarketingPost(request.getBusinessId(), request.getContext())));
    }

    @PostMapping("/invoice-summary/{invoiceId}")
    public ResponseEntity<ApiResponse<AIResponse>> summarizeInvoice(@PathVariable Long invoiceId) {
        return ResponseEntity.ok(ApiResponse.ok(aiService.summarizeInvoice(invoiceId)));
    }
}
