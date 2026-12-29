package com.smartbiz.smartbiz_backend.service.impl;

import com.smartbiz.smartbiz_backend.security.AccessGuard;
import com.smartbiz.smartbiz_backend.dto.ProductRequest;
import com.smartbiz.smartbiz_backend.dto.ProductResponse;
import com.smartbiz.smartbiz_backend.entity.Business;
import com.smartbiz.smartbiz_backend.entity.Product;
import com.smartbiz.smartbiz_backend.entity.Supplier;
import com.smartbiz.smartbiz_backend.repository.BusinessRepo;
import com.smartbiz.smartbiz_backend.repository.ProductRepo;
import com.smartbiz.smartbiz_backend.repository.SupplierRepo;
import com.smartbiz.smartbiz_backend.service.ProductService;
import com.smartbiz.smartbiz_backend.service.SubscriptionValidationService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ProductServiceImpl implements ProductService {

    private final ProductRepo productRepo;
    private final BusinessRepo businessRepo;
    private final SupplierRepo supplierRepo;
    private final SubscriptionValidationService subscriptionValidationService;
    private final AccessGuard accessGuard;

    @Override
    public ProductResponse saveProduct(ProductRequest productRequest) {
        accessGuard.requireBusiness(productRequest.getBusinessId());
        subscriptionValidationService.validateProductLimit(productRequest.getBusinessId());
        Business business = businessRepo.findById(productRequest.getBusinessId())
                .orElseThrow(() -> new RuntimeException("Business not found"));

        Supplier supplier = findSupplier(productRequest.getSupplierId(), productRequest.getBusinessId());

        Product product = new Product();
        product.setName(productRequest.getName());
        product.setCategory(productRequest.getCategory());
        product.setCost(productRequest.getCost());
        product.setQuantity(productRequest.getQuantity());
        product.setBusiness(business);
        product.setSupplier(supplier);

        Product save = productRepo.save(product);

        return mapToResponse(save);
    }

    @Override
    public boolean updateProduct(Long businessId, Long productId, ProductRequest productRequest) {
        accessGuard.requireBusiness(businessId);
        Product update = productRepo.findById(productId).orElseThrow(() -> new RuntimeException("Product not found"));
        // Optional: validate business
        if (!update.getBusiness().getBusinessId().equals(businessId)) {
            throw new RuntimeException("Product does not belong to this business");
        }

        update.setName(productRequest.getName());
        update.setCategory(productRequest.getCategory());
        update.setCost(productRequest.getCost());
        update.setQuantity(productRequest.getQuantity());
        update.setSupplier(findSupplier(productRequest.getSupplierId(), businessId));

        productRepo.save(update);

        return true;
    }

    @Override
    public boolean deleteProduct(Long businessId, Long productId) {
        accessGuard.requireBusiness(businessId);
        Product delete = productRepo.findById(productId).orElseThrow(() -> new RuntimeException("Product not found"));
        if (!delete.getBusiness().getBusinessId().equals(businessId)) {
            throw new RuntimeException("Product does not belong to this business");
        }
        productRepo.delete(delete);
        return true;
    }

    @Override
    public List<ProductResponse> getLowStock(Long businessId) {
        accessGuard.requireBusiness(businessId);
        return productRepo.findByBusiness_BusinessIdAndQuantityLessThanEqual(businessId, 20).stream().map(this::mapToResponse).collect(Collectors.toList());
    }

    @Override
    public ProductResponse findProduct(Long productId) {
        Product product = productRepo.findById(productId)
                .orElseThrow(() -> new RuntimeException("Product not found"));
        accessGuard.requireBusiness(product.getBusiness());
        return mapToResponse(product);
    }

    @Override
    public List<ProductResponse> getAllProduct() {
        List<Product> allProducts = accessGuard.isAdmin()
                ? productRepo.findAll()
                : productRepo.findByBusiness_BusinessId(accessGuard.currentBusinessId());
        return allProducts.stream()
                .map(this::mapToResponse)
                .toList();
    }

    private Supplier findSupplier(Long supplierId, Long businessId) {
        if (supplierId == null) return null;
        return supplierRepo.findById(supplierId)
                .filter(s -> s.getBusiness() != null && businessId.equals(s.getBusiness().getBusinessId()))
                .orElseThrow(() -> new RuntimeException("Supplier not found"));
    }

    private ProductResponse mapToResponse(Product product) {
        return ProductResponse.builder()
                .id(product.getProductId())
                .name(product.getName())
                .category(product.getCategory())
                .cost(product.getCost())
                .quantity(product.getQuantity())
                .supplierId(product.getSupplier() != null ? product.getSupplier().getSupplierId() : null)
                .supplierName(product.getSupplier() != null ? product.getSupplier().getName() : null)
                .createdAt(product.getCreatedAt())
                .build();
    }
}
