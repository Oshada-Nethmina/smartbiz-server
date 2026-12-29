package com.smartbiz.smartbiz_backend.controller;

import com.smartbiz.smartbiz_backend.dto.response.ApiResponse;
import com.smartbiz.smartbiz_backend.dto.response.BusinessResponse;
import com.smartbiz.smartbiz_backend.service.BusinessService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/v1/business")
@RequiredArgsConstructor
public class BusinessController {

    private final BusinessService businessService;

    @GetMapping("/find/{id}")
    public ResponseEntity<ApiResponse<BusinessResponse>> findById(@PathVariable Long id) {
        return ResponseEntity.ok(ApiResponse.ok(businessService.findById(id)));
    }

    @PreAuthorize("hasRole('ADMIN')")
    @GetMapping
    public ResponseEntity<ApiResponse<List<BusinessResponse>>> getAll() {
        return ResponseEntity.ok(ApiResponse.ok(businessService.getAll()));
    }
}
