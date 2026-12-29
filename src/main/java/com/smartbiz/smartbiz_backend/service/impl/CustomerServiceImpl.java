package com.smartbiz.smartbiz_backend.service.impl;

import com.smartbiz.smartbiz_backend.security.AccessGuard;
import com.smartbiz.smartbiz_backend.dto.CustomerRequest;
import com.smartbiz.smartbiz_backend.dto.CustomerResponse;
import com.smartbiz.smartbiz_backend.entity.Business;
import com.smartbiz.smartbiz_backend.entity.Customer;
import com.smartbiz.smartbiz_backend.repository.BusinessRepo;
import com.smartbiz.smartbiz_backend.repository.CustomerRepo;
import com.smartbiz.smartbiz_backend.service.CustomerService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class CustomerServiceImpl implements CustomerService {

    private final CustomerRepo customerRepo;
    private final BusinessRepo businessRepo;
    private final AccessGuard accessGuard;

    @Override
    public CustomerResponse saveCustomer(CustomerRequest customerRequest) {
        accessGuard.requireBusiness(customerRequest.getBusinessId());
        Business business = businessRepo.findById(customerRequest.getBusinessId())
                .orElseThrow(() -> new RuntimeException("Business not found"));

        Customer customer = new Customer();
        customer.setName(customerRequest.getName());
        customer.setEmail(customerRequest.getEmail());
        customer.setAddress(customerRequest.getAddress());
        customer.setPhoneNumber(customerRequest.getPhoneNumber());
        customer.setBusiness(business);

        Customer save = customerRepo.save(customer);

        return mapToResponse(save);
    }

    @Override
    public CustomerResponse findCustomer(Long id) {
        return mapToResponse(getOwned(id));
    }

    @Override
    public boolean updateCustomer(Long id, CustomerRequest customerRequest) {

        Customer update = getOwned(id);

        update.setName(customerRequest.getName());
        update.setEmail(customerRequest.getEmail());
        update.setAddress(customerRequest.getAddress());
        update.setPhoneNumber(customerRequest.getPhoneNumber());
        

        customerRepo.save(update);

        return true;
    }


    @Override
    public void deleteCustomer(Long id) {
        Customer delete = getOwned(id);
        customerRepo.delete(delete);
    }

    @Override
    public List<CustomerResponse> getAllCustomers() {
        List<Customer> allCustomers = accessGuard.isAdmin()
                ? customerRepo.findAll()
                : customerRepo.findByBusiness_BusinessId(accessGuard.currentBusinessId());
        return allCustomers.stream()
                .map(this::mapToResponse)
                .toList();
    }

    private Customer getOwned(Long id) {
        Customer customer = customerRepo.findById(id)
                .orElseThrow(() -> new RuntimeException("Customer not found"));
        accessGuard.requireBusiness(customer.getBusiness());
        return customer;
    }

    private CustomerResponse mapToResponse(Customer customer) {
        return CustomerResponse.builder()
                .id(customer.getCustomerId())
                .name(customer.getName())
                .address(customer.getAddress())
                .phone(customer.getPhoneNumber())
                .email(customer.getEmail())
                .createdAt(customer.getCreatedAt())
                .build();
    }
}
