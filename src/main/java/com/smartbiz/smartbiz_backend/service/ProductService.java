package com.smartbiz.smartbiz_backend.service;

import com.smartbiz.smartbiz_backend.dto.request.ProductRequest;
import com.smartbiz.smartbiz_backend.dto.response.ProductResponse;

import java.util.List;

public interface ProductService {

    ProductResponse saveProduct(ProductRequest request);

    ProductResponse updateProduct(Long businessId, Long productId, ProductRequest request);

    ProductResponse findProduct(Long productId);

    void deleteProduct(Long businessId, Long productId);

    List<ProductResponse> getLowStock(Long businessId);

    List<ProductResponse> getAllProduct();
}
