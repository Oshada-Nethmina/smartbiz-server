package com.smartbiz.smartbiz_backend.service.impl;

import com.smartbiz.smartbiz_backend.dto.response.InvoiceResponse;
import com.smartbiz.smartbiz_backend.entity.Sales;
import com.smartbiz.smartbiz_backend.exception.ResourceNotFoundException;
import com.smartbiz.smartbiz_backend.mapper.SalesMapper;
import com.smartbiz.smartbiz_backend.repository.InvoiceItemRepo;
import com.smartbiz.smartbiz_backend.repository.SalesRepo;
import com.smartbiz.smartbiz_backend.security.AccessGuard;
import com.smartbiz.smartbiz_backend.service.InvoiceService;
import com.smartbiz.smartbiz_backend.service.SalesService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class InvoiceServiceImpl implements InvoiceService {

    private final SalesRepo salesRepo;
    private final InvoiceItemRepo invoiceItemRepo;
    private final SalesService salesService;
    private final AccessGuard accessGuard;
    private final SalesMapper salesMapper;

    @Override
    public List<InvoiceResponse> getAllInvoices(Long businessId) {
        accessGuard.requireBusiness(businessId);
        return salesRepo.findByBusiness_BusinessId(businessId).stream().map(this::toInvoice).toList();
    }

    @Override
    public InvoiceResponse findInvoice(Long salesId) {
        Sales sales = salesRepo.findById(salesId)
                .orElseThrow(() -> new ResourceNotFoundException("Invoice"));
        accessGuard.requireBusiness(sales.getBusiness());
        return toInvoice(sales);
    }

    @Override
    public void deleteInvoice(Long salesId) {
        salesService.deleteSales(salesId);
    }

    private InvoiceResponse toInvoice(Sales sales) {
        return salesMapper.toInvoice(sales, invoiceItemRepo.findBySalesSalesId(sales.getSalesId()));
    }
}
