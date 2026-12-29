package com.smartbiz.smartbiz_backend.service;

import com.smartbiz.smartbiz_backend.dto.request.CustomerRequest;
import com.smartbiz.smartbiz_backend.dto.response.CustomerResponse;

import java.util.List;

public interface CustomerService {

    CustomerResponse saveCustomer(CustomerRequest request);

    CustomerResponse updateCustomer(Long id, CustomerRequest request);

    CustomerResponse findCustomer(Long id);

    void deleteCustomer(Long id);

    List<CustomerResponse> getAllCustomers();
}
