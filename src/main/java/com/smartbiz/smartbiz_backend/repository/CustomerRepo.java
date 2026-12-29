package com.smartbiz.smartbiz_backend.repository;

import java.util.List;
import com.smartbiz.smartbiz_backend.entity.Customer;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CustomerRepo extends JpaRepository<Customer,Long> {
    List<Customer> findByBusiness_BusinessId(Long businessId);
}
