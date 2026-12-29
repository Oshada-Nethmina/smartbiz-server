package com.smartbiz.smartbiz_backend.service.impl;

import com.smartbiz.smartbiz_backend.dto.request.SupplierRequest;
import com.smartbiz.smartbiz_backend.dto.response.SupplierResponse;
import com.smartbiz.smartbiz_backend.entity.Supplier;
import com.smartbiz.smartbiz_backend.exception.ResourceNotFoundException;
import com.smartbiz.smartbiz_backend.mapper.SupplierMapper;
import com.smartbiz.smartbiz_backend.repository.BusinessRepo;
import com.smartbiz.smartbiz_backend.repository.SupplierRepo;
import com.smartbiz.smartbiz_backend.security.AccessGuard;
import com.smartbiz.smartbiz_backend.service.SupplierService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class SupplierServiceImpl implements SupplierService {

    private final SupplierRepo supplierRepo;
    private final BusinessRepo businessRepo;
    private final AccessGuard accessGuard;
    private final SupplierMapper supplierMapper;

    @Override
    public SupplierResponse saveSupplier(SupplierRequest request) {
        accessGuard.requireBusiness(request.getBusinessId());
        Supplier supplier = new Supplier();
        supplier.setBusiness(businessRepo.findById(request.getBusinessId())
                .orElseThrow(() -> new ResourceNotFoundException("Business")));
        supplierMapper.apply(request, supplier);
        return supplierMapper.toResponse(supplierRepo.save(supplier));
    }

    @Override
    public SupplierResponse updateSupplier(Long supplierId, SupplierRequest request) {
        Supplier supplier = getOwned(supplierId);
        supplierMapper.apply(request, supplier);
        return supplierMapper.toResponse(supplierRepo.save(supplier));
    }

    @Override
    public SupplierResponse searchSupplier(Long supplierId) {
        return supplierMapper.toResponse(getOwned(supplierId));
    }

    @Override
    public void deleteSupplier(Long supplierId) {
        supplierRepo.delete(getOwned(supplierId));
    }

    @Override
    public List<SupplierResponse> getAllSuppliers() {
        List<Supplier> suppliers = accessGuard.isAdmin()
                ? supplierRepo.findAll()
                : supplierRepo.findByBusiness_BusinessId(accessGuard.currentBusinessId());
        return suppliers.stream().map(supplierMapper::toResponse).toList();
    }

    private Supplier getOwned(Long supplierId) {
        Supplier supplier = supplierRepo.findById(supplierId)
                .orElseThrow(() -> new ResourceNotFoundException("Supplier"));
        accessGuard.requireBusiness(supplier.getBusiness());
        return supplier;
    }
}
