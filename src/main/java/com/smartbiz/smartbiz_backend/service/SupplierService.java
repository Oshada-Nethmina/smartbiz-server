package com.smartbiz.smartbiz_backend.service;

import com.smartbiz.smartbiz_backend.dto.request.SupplierRequest;
import com.smartbiz.smartbiz_backend.dto.response.SupplierResponse;

import java.util.List;

public interface SupplierService {

    SupplierResponse saveSupplier(SupplierRequest request);

    SupplierResponse updateSupplier(Long supplierId, SupplierRequest request);

    SupplierResponse searchSupplier(Long supplierId);

    void deleteSupplier(Long supplierId);

    List<SupplierResponse> getAllSuppliers();
}
