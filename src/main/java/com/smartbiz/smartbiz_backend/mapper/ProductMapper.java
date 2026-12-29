package com.smartbiz.smartbiz_backend.mapper;

import com.smartbiz.smartbiz_backend.dto.request.ProductRequest;
import com.smartbiz.smartbiz_backend.dto.response.ProductResponse;
import com.smartbiz.smartbiz_backend.entity.Product;
import com.smartbiz.smartbiz_backend.entity.Supplier;
import org.springframework.stereotype.Component;

@Component
public class ProductMapper {

    public ProductResponse toResponse(Product product) {
        Supplier supplier = product.getSupplier();
        return ProductResponse.builder()
                .id(product.getProductId())
                .name(product.getName())
                .category(product.getCategory())
                .cost(product.getCost())
                .quantity(product.getQuantity())
                .supplierId(supplier != null ? supplier.getSupplierId() : null)
                .supplierName(supplier != null ? supplier.getName() : null)
                .createdAt(product.getCreatedAt())
                .build();
    }

    public void apply(ProductRequest request, Supplier supplier, Product product) {
        product.setName(request.getName());
        product.setCategory(request.getCategory());
        product.setCost(request.getCost());
        product.setQuantity(request.getQuantity());
        product.setSupplier(supplier);
    }
}
