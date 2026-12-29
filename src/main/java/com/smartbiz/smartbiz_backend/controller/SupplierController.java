package com.smartbiz.smartbiz_backend.controller;

import com.smartbiz.smartbiz_backend.dto.request.SupplierRequest;
import com.smartbiz.smartbiz_backend.dto.response.ApiResponse;
import com.smartbiz.smartbiz_backend.dto.response.SupplierResponse;
import com.smartbiz.smartbiz_backend.service.SupplierService;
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
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/v1/supplier")
@RequiredArgsConstructor
public class SupplierController {

    private final SupplierService supplierService;

    @PostMapping("/save")
    public ResponseEntity<ApiResponse<SupplierResponse>> saveSupplier(@Valid @RequestBody SupplierRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(ApiResponse.ok(supplierService.saveSupplier(request)));
    }

    @PutMapping("/update/{supplierId}")
    public ResponseEntity<ApiResponse<SupplierResponse>> updateSupplier(@PathVariable Long supplierId, @Valid @RequestBody SupplierRequest request) {
        return ResponseEntity.ok(ApiResponse.ok(supplierService.updateSupplier(supplierId, request)));
    }

    @GetMapping("/search/{supplierId}")
    public ResponseEntity<ApiResponse<SupplierResponse>> searchSupplier(@PathVariable Long supplierId) {
        return ResponseEntity.ok(ApiResponse.ok(supplierService.searchSupplier(supplierId)));
    }

    @DeleteMapping("/delete/{supplierId}")
    public ResponseEntity<Void> deleteSupplier(@PathVariable Long supplierId) {
        supplierService.deleteSupplier(supplierId);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/getAll")
    public ResponseEntity<ApiResponse<List<SupplierResponse>>> getAllSupplier() {
        return ResponseEntity.ok(ApiResponse.ok(supplierService.getAllSuppliers()));
    }
}
