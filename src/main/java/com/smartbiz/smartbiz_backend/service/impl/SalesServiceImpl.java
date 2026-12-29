package com.smartbiz.smartbiz_backend.service.impl;

import com.smartbiz.smartbiz_backend.dto.request.SalesItemRequest;
import com.smartbiz.smartbiz_backend.dto.request.SalesRequest;
import com.smartbiz.smartbiz_backend.dto.response.ChartDataPoint;
import com.smartbiz.smartbiz_backend.dto.response.SalesResponse;
import com.smartbiz.smartbiz_backend.dto.response.SalesSummaryResponse;
import com.smartbiz.smartbiz_backend.entity.Customer;
import com.smartbiz.smartbiz_backend.entity.InvoiceItem;
import com.smartbiz.smartbiz_backend.entity.Product;
import com.smartbiz.smartbiz_backend.entity.Sales;
import com.smartbiz.smartbiz_backend.enums.ReportPeriod;
import com.smartbiz.smartbiz_backend.exception.InsufficientStockException;
import com.smartbiz.smartbiz_backend.exception.ResourceNotFoundException;
import com.smartbiz.smartbiz_backend.mapper.SalesMapper;
import com.smartbiz.smartbiz_backend.repository.BusinessRepo;
import com.smartbiz.smartbiz_backend.repository.CustomerRepo;
import com.smartbiz.smartbiz_backend.repository.InvoiceItemRepo;
import com.smartbiz.smartbiz_backend.repository.ProductRepo;
import com.smartbiz.smartbiz_backend.repository.SalesRepo;
import com.smartbiz.smartbiz_backend.security.AccessGuard;
import com.smartbiz.smartbiz_backend.service.BusinessFiguresService;
import com.smartbiz.smartbiz_backend.service.SalesService;
import com.smartbiz.smartbiz_backend.util.PeriodUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class SalesServiceImpl implements SalesService {

    private final SalesRepo salesRepo;
    private final BusinessRepo businessRepo;
    private final CustomerRepo customerRepo;
    private final ProductRepo productRepo;
    private final InvoiceItemRepo invoiceItemRepo;
    private final AccessGuard accessGuard;
    private final BusinessFiguresService businessFiguresService;
    private final SalesMapper salesMapper;

    @Override
    @Transactional
    public SalesResponse saveSales(SalesRequest request) {
        accessGuard.requireBusiness(request.getBusinessId());
        Sales sales = new Sales();
        sales.setBusiness(businessRepo.findById(request.getBusinessId())
                .orElseThrow(() -> new ResourceNotFoundException("Business")));
        sales.setSalesDate(LocalDateTime.now()); // replaced by the request's date when it has one
        applyRequest(request, sales);
        return toResponse(sales);
    }

    @Override
    @Transactional
    public SalesResponse updateSales(Long salesId, SalesRequest request) {
        Sales sales = getOwned(salesId);
        invoiceItemRepo.deleteAll(restoreStock(salesId));
        applyRequest(request, sales);
        return toResponse(sales);
    }

    @Override
    public SalesResponse searchSales(Long salesId) {
        return toResponse(getOwned(salesId));
    }

    @Override
    @Transactional
    public void deleteSales(Long salesId) {
        Sales sales = getOwned(salesId);
        restoreStock(salesId);
        salesRepo.delete(sales);
    }

    @Override
    public List<SalesResponse> getAllSales() {
        List<Sales> sales = accessGuard.isAdmin()
                ? salesRepo.findAll()
                : salesRepo.findByBusinessBusinessIdOrderBySalesDateDesc(accessGuard.currentBusinessId());
        return sales.stream().map(this::toResponse).toList();
    }

    @Override
    public SalesSummaryResponse getSalesSummary(Long businessId, ReportPeriod period) {
        accessGuard.requireBusiness(businessId);
        List<ChartDataPoint> chart = businessFiguresService.getChart(businessId, PeriodUtils.buckets(period));
        double current = chart.get(chart.size() - 1).getRevenue();
        double previous = chart.get(chart.size() - 2).getRevenue();
        return SalesSummaryResponse.builder()
                .totalRevenue(current)
                .change(PeriodUtils.percentChange(current, previous))
                .chartData(chart)
                .recentSales(salesRepo.findTop5ByBusinessBusinessIdOrderBySalesDateDescSalesIdDesc(businessId)
                        .stream().map(this::toResponse).toList())
                .build();
    }

    private void applyRequest(SalesRequest request, Sales sales) {
        sales.setCustomer(findCustomer(request.getCustomerId()));
        sales.setUser(accessGuard.currentUser().orElse(null));
        sales.setPaymentMethod(request.getPaymentMethod());
        if (request.getSalesDate() != null) {
            sales.setSalesDate(request.getSalesDate().atStartOfDay());
        }
        sales.setTotalAmount(0.0);
        salesRepo.save(sales);

        // The total is worked out here, not taken from the client. Any failure rolls back the whole sale.
        double total = 0;
        for (SalesItemRequest item : request.getItems()) {
            total += sellItem(sales, item);
        }
        sales.setTotalAmount(total);
        salesRepo.save(sales);
    }

    /** Records one line of the sale, takes it out of stock and returns its subtotal. */
    private double sellItem(Sales sales, SalesItemRequest item) {
        Product product = productRepo.findById(item.getProductId())
                .orElseThrow(() -> new ResourceNotFoundException("Product"));
        accessGuard.requireBusiness(product.getBusiness());

        int stock = product.getQuantity() != null ? product.getQuantity() : 0;
        if (stock < item.getQuantity()) {
            throw new InsufficientStockException(product.getName(), stock);
        }

        double subtotal = item.getPrice() * item.getQuantity();
        invoiceItemRepo.save(InvoiceItem.builder()
                .sales(sales)
                .product(product)
                .quantity(item.getQuantity())
                .price(item.getPrice())
                .subtotal(subtotal)
                .build());
        product.setQuantity(stock - item.getQuantity());
        productRepo.save(product);
        return subtotal;
    }

    /** Puts the items of a sale back into stock and returns those items. */
    private List<InvoiceItem> restoreStock(Long salesId) {
        List<InvoiceItem> items = invoiceItemRepo.findBySalesSalesId(salesId);
        for (InvoiceItem item : items) {
            Product product = item.getProduct();
            if (product != null) {
                int stock = product.getQuantity() != null ? product.getQuantity() : 0;
                product.setQuantity(stock + item.getQuantity());
                productRepo.save(product);
            }
        }
        return items;
    }

    private Customer findCustomer(Long customerId) {
        if (customerId == null) return null;
        Customer customer = customerRepo.findById(customerId)
                .orElseThrow(() -> new ResourceNotFoundException("Customer"));
        accessGuard.requireBusiness(customer.getBusiness());
        return customer;
    }

    private Sales getOwned(Long salesId) {
        Sales sales = salesRepo.findById(salesId)
                .orElseThrow(() -> new ResourceNotFoundException("Sale"));
        accessGuard.requireBusiness(sales.getBusiness());
        return sales;
    }

    private SalesResponse toResponse(Sales sales) {
        return salesMapper.toResponse(sales, invoiceItemRepo.findBySalesSalesId(sales.getSalesId()));
    }
}
