package com.smartbiz.smartbiz_backend.controller;

import com.smartbiz.smartbiz_backend.dto.request.SubscriptionRequest;
import com.smartbiz.smartbiz_backend.dto.response.ApiResponse;
import com.smartbiz.smartbiz_backend.dto.response.SubscriptionResponse;
import com.smartbiz.smartbiz_backend.dto.response.SubscriptionStatisticsResponse;
import com.smartbiz.smartbiz_backend.service.SubscriptionService;
import com.smartbiz.smartbiz_backend.service.SubscriptionStatisticsService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/subscriptions")
@RequiredArgsConstructor
public class SubscriptionController {
    private final SubscriptionService subscriptionService;
    private final SubscriptionStatisticsService subscriptionStatisticsService;

    @PostMapping("/subscribe")
    public ResponseEntity<ApiResponse<SubscriptionResponse>> subscribe(
            @Valid @RequestBody SubscriptionRequest request) {

        SubscriptionResponse response =
                subscriptionService.subscribe(request);

        return ResponseEntity.ok(ApiResponse.ok(response));
    }

    @GetMapping("/business/{businessId}")
    public ResponseEntity<ApiResponse<SubscriptionResponse>>
    getBusinessSubscription(@PathVariable Long businessId) {

        return ResponseEntity.ok(
                ApiResponse.ok(
                        subscriptionService.getBusinessSubscription(businessId)
                )
        );
    }

    @DeleteMapping("/cancel/{businessId}")
    public ResponseEntity<Void> cancelSubscription(
            @PathVariable Long businessId) {

        subscriptionService.cancelSubscription(businessId);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/getAll")
    public ResponseEntity<ApiResponse<List<SubscriptionResponse>>>
    getAllSubscriptions() {

        return ResponseEntity.ok(
                ApiResponse.ok(subscriptionService.getAllSubscriptions())
        );
    }

    @GetMapping("/statistics")
    public ResponseEntity<ApiResponse<SubscriptionStatisticsResponse>>
    getStatistics() {

        return ResponseEntity.ok(
                ApiResponse.ok(
                        subscriptionStatisticsService.getStatistics()
                )
        );


    }
}
