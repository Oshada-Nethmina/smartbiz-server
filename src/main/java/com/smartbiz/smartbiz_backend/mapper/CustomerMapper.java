package com.smartbiz.smartbiz_backend.mapper;

import com.smartbiz.smartbiz_backend.dto.request.CustomerRequest;
import com.smartbiz.smartbiz_backend.dto.response.CustomerResponse;
import com.smartbiz.smartbiz_backend.entity.Customer;
import org.springframework.stereotype.Component;

@Component
public class CustomerMapper {

    public CustomerResponse toResponse(Customer customer) {
        return CustomerResponse.builder()
                .id(customer.getCustomerId())
                .name(customer.getName())
                .address(customer.getAddress())
                .phone(customer.getPhoneNumber())
                .email(customer.getEmail())
                .createdAt(customer.getCreatedAt())
                .build();
    }

    public void apply(CustomerRequest request, Customer customer) {
        customer.setName(request.getName());
        customer.setEmail(request.getEmail());
        customer.setAddress(request.getAddress());
        customer.setPhoneNumber(request.getPhoneNumber());
    }
}
