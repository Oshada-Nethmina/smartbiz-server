package com.smartbiz.smartbiz_backend.controller;

import com.smartbiz.smartbiz_backend.dto.request.ProductRequest;
import com.smartbiz.smartbiz_backend.dto.response.ApiResponse;
import com.smartbiz.smartbiz_backend.dto.response.ProductResponse;
import com.smartbiz.smartbiz_backend.service.ProductService;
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
@RequestMapping("/api/v1/product")
@RequiredArgsConstructor
public class ProductController {

    private final ProductService productService;

    @PostMapping("/save")
    public ResponseEntity<ApiResponse<ProductResponse>> saveProduct(@Valid @RequestBody ProductRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(ApiResponse.ok(productService.saveProduct(request)));
    }

    @PutMapping("/update/{businessId}/{productId}")
    public ResponseEntity<ApiResponse<ProductResponse>> updateProduct(@PathVariable Long businessId, @PathVariable Long productId,
            @Valid @RequestBody ProductRequest request) {
        return ResponseEntity.ok(ApiResponse.ok(productService.updateProduct(businessId, productId, request)));
    }

    @GetMapping("/search/{productId}")
    public ResponseEntity<ApiResponse<ProductResponse>> searchProduct(@PathVariable Long productId) {
        return ResponseEntity.ok(ApiResponse.ok(productService.findProduct(productId)));
    }

    @DeleteMapping("/delete/{businessId}/{productId}")
    public ResponseEntity<Void> deleteProduct(@PathVariable Long businessId, @PathVariable Long productId) {
        productService.deleteProduct(businessId, productId);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/low-stock")
    public ResponseEntity<ApiResponse<List<ProductResponse>>> getLowStock(@RequestParam Long businessId) {
        return ResponseEntity.ok(ApiResponse.ok(productService.getLowStock(businessId)));
    }

    @GetMapping("/getAll")
    public ResponseEntity<ApiResponse<List<ProductResponse>>> getAllProduct() {
        return ResponseEntity.ok(ApiResponse.ok(productService.getAllProduct()));
    }
}
