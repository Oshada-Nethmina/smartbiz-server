package com.smartbiz.smartbiz_backend.repository;

import java.util.List;
import com.smartbiz.smartbiz_backend.entity.Supplier;
import org.springframework.data.jpa.repository.JpaRepository;

public interface SupplierRepo extends JpaRepository<Supplier,Long> {
    List<Supplier> findByBusiness_BusinessId(Long businessId);
}
