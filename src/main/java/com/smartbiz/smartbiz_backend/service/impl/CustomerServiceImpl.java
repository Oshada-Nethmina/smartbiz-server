package com.smartbiz.smartbiz_backend.service.impl;

import com.smartbiz.smartbiz_backend.dto.request.CustomerRequest;
import com.smartbiz.smartbiz_backend.dto.response.CustomerResponse;
import com.smartbiz.smartbiz_backend.entity.Customer;
import com.smartbiz.smartbiz_backend.exception.ResourceNotFoundException;
import com.smartbiz.smartbiz_backend.mapper.CustomerMapper;
import com.smartbiz.smartbiz_backend.repository.BusinessRepo;
import com.smartbiz.smartbiz_backend.repository.CustomerRepo;
import com.smartbiz.smartbiz_backend.security.AccessGuard;
import com.smartbiz.smartbiz_backend.service.CustomerService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class CustomerServiceImpl implements CustomerService {

    private final CustomerRepo customerRepo;
    private final BusinessRepo businessRepo;
    private final AccessGuard accessGuard;
    private final CustomerMapper customerMapper;

    @Override
    public CustomerResponse saveCustomer(CustomerRequest request) {
        accessGuard.requireBusiness(request.getBusinessId());
        Customer customer = new Customer();
        customer.setBusiness(businessRepo.findById(request.getBusinessId())
                .orElseThrow(() -> new ResourceNotFoundException("Business")));
        customerMapper.apply(request, customer);
        return customerMapper.toResponse(customerRepo.save(customer));
    }

    @Override
    public CustomerResponse updateCustomer(Long id, CustomerRequest request) {
        Customer customer = getOwned(id);
        customerMapper.apply(request, customer);
        return customerMapper.toResponse(customerRepo.save(customer));
    }

    @Override
    public CustomerResponse findCustomer(Long id) {
        return customerMapper.toResponse(getOwned(id));
    }

    @Override
    public void deleteCustomer(Long id) {
        customerRepo.delete(getOwned(id));
    }

    @Override
    public List<CustomerResponse> getAllCustomers() {
        List<Customer> customers = accessGuard.isAdmin()
                ? customerRepo.findAll()
                : customerRepo.findByBusiness_BusinessId(accessGuard.currentBusinessId());
        return customers.stream().map(customerMapper::toResponse).toList();
    }

    private Customer getOwned(Long id) {
        Customer customer = customerRepo.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Customer"));
        accessGuard.requireBusiness(customer.getBusiness());
        return customer;
    }
}
