package com.smartbiz.smartbiz_backend.service.impl;

import com.smartbiz.smartbiz_backend.constants.AppConstants;
import com.smartbiz.smartbiz_backend.dto.request.ProductRequest;
import com.smartbiz.smartbiz_backend.dto.response.ProductResponse;
import com.smartbiz.smartbiz_backend.entity.Product;
import com.smartbiz.smartbiz_backend.entity.Supplier;
import com.smartbiz.smartbiz_backend.exception.ResourceNotFoundException;
import com.smartbiz.smartbiz_backend.mapper.ProductMapper;
import com.smartbiz.smartbiz_backend.repository.BusinessRepo;
import com.smartbiz.smartbiz_backend.repository.ProductRepo;
import com.smartbiz.smartbiz_backend.repository.SupplierRepo;
import com.smartbiz.smartbiz_backend.security.AccessGuard;
import com.smartbiz.smartbiz_backend.service.ProductService;
import com.smartbiz.smartbiz_backend.service.SubscriptionValidationService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class ProductServiceImpl implements ProductService {

    private final ProductRepo productRepo;
    private final BusinessRepo businessRepo;
    private final SupplierRepo supplierRepo;
    private final SubscriptionValidationService subscriptionValidationService;
    private final AccessGuard accessGuard;
    private final ProductMapper productMapper;

    @Override
    public ProductResponse saveProduct(ProductRequest request) {
        Long businessId = request.getBusinessId();
        accessGuard.requireBusiness(businessId);
        subscriptionValidationService.validateProductLimit(businessId);

        Product product = new Product();
        product.setBusiness(businessRepo.findById(businessId)
                .orElseThrow(() -> new ResourceNotFoundException("Business")));
        productMapper.apply(request, findSupplier(request.getSupplierId(), businessId), product);
        return productMapper.toResponse(productRepo.save(product));
    }

    @Override
    public ProductResponse updateProduct(Long businessId, Long productId, ProductRequest request) {
        Product product = getOwned(businessId, productId);
        productMapper.apply(request, findSupplier(request.getSupplierId(), businessId), product);
        return productMapper.toResponse(productRepo.save(product));
    }

    @Override
    public ProductResponse findProduct(Long productId) {
        Product product = productRepo.findById(productId)
                .orElseThrow(() -> new ResourceNotFoundException("Product"));
        accessGuard.requireBusiness(product.getBusiness());
        return productMapper.toResponse(product);
    }

    @Override
    public void deleteProduct(Long businessId, Long productId) {
        productRepo.delete(getOwned(businessId, productId));
    }

    @Override
    public List<ProductResponse> getLowStock(Long businessId) {
        accessGuard.requireBusiness(businessId);
        return productRepo.findByBusiness_BusinessIdAndQuantityLessThanEqual(businessId, AppConstants.LOW_STOCK_THRESHOLD)
                .stream().map(productMapper::toResponse).toList();
    }

    @Override
    public List<ProductResponse> getAllProduct() {
        List<Product> products = accessGuard.isAdmin()
                ? productRepo.findAll()
                : productRepo.findByBusiness_BusinessId(accessGuard.currentBusinessId());
        return products.stream().map(productMapper::toResponse).toList();
    }

    private Product getOwned(Long businessId, Long productId) {
        accessGuard.requireBusiness(businessId);
        return productRepo.findById(productId)
                .filter(p -> p.getBusiness() != null && businessId.equals(p.getBusiness().getBusinessId()))
                .orElseThrow(() -> new ResourceNotFoundException("Product"));
    }

    private Supplier findSupplier(Long supplierId, Long businessId) {
        if (supplierId == null) return null;
        return supplierRepo.findById(supplierId)
                .filter(s -> s.getBusiness() != null && businessId.equals(s.getBusiness().getBusinessId()))
                .orElseThrow(() -> new ResourceNotFoundException("Supplier"));
    }
}
