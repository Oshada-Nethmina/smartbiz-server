package com.smartbiz.smartbiz_backend.mapper;

import com.smartbiz.smartbiz_backend.dto.request.SupplierRequest;
import com.smartbiz.smartbiz_backend.dto.response.SupplierResponse;
import com.smartbiz.smartbiz_backend.entity.Supplier;
import org.springframework.stereotype.Component;

@Component
public class SupplierMapper {

    public SupplierResponse toResponse(Supplier supplier) {
        return SupplierResponse.builder()
                .id(supplier.getSupplierId())
                .name(supplier.getName())
                .phone(supplier.getPhone())
                .email(supplier.getEmail())
                .createdAt(supplier.getCreatedAt())
                .build();
    }

    public void apply(SupplierRequest request, Supplier supplier) {
        supplier.setName(request.getName());
        supplier.setEmail(request.getEmail());
        supplier.setPhone(request.getPhone());
    }
}
