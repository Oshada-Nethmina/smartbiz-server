package com.smartbiz.smartbiz_backend.mapper;

import com.smartbiz.smartbiz_backend.constants.AppConstants;
import com.smartbiz.smartbiz_backend.dto.response.InvoiceResponse;
import com.smartbiz.smartbiz_backend.dto.response.SalesItemResponse;
import com.smartbiz.smartbiz_backend.dto.response.SalesResponse;
import com.smartbiz.smartbiz_backend.entity.InvoiceItem;
import com.smartbiz.smartbiz_backend.entity.Product;
import com.smartbiz.smartbiz_backend.entity.Sales;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class SalesMapper {

    public SalesResponse toResponse(Sales sales, List<InvoiceItem> items) {
        return SalesResponse.builder()
                .id(sales.getSalesId())
                .invoiceId(sales.getSalesId()) // an invoice is the printable view of its sale
                .customerName(customerName(sales))
                .paymentMethod(sales.getPaymentMethod())
                .salesDate(sales.getSalesDate())
                .totalAmount(sales.getTotalAmount())
                .items(toItems(items))
                .createdAt(sales.getCreatedAt())
                .build();
    }

    public InvoiceResponse toInvoice(Sales sales, List<InvoiceItem> items) {
        return InvoiceResponse.builder()
                .id(sales.getSalesId())
                .salesId(sales.getSalesId())
                .customerName(customerName(sales))
                .customerEmail(sales.getCustomer() != null ? sales.getCustomer().getEmail() : null)
                .paymentMethod(sales.getPaymentMethod())
                .totalAmount(sales.getTotalAmount())
                .items(toItems(items))
                .createdAt(sales.getCreatedAt())
                .build();
    }

    private String customerName(Sales sales) {
        return sales.getCustomer() != null ? sales.getCustomer().getName() : AppConstants.WALK_IN_CUSTOMER;
    }

    private List<SalesItemResponse> toItems(List<InvoiceItem> items) {
        return items.stream().map(item -> {
            Product product = item.getProduct();
            return SalesItemResponse.builder()
                    .productId(product != null ? product.getProductId() : null)
                    .productName(product != null ? product.getName() : null)
                    .quantity(item.getQuantity())
                    .price(item.getPrice())
                    .subtotal(item.getSubtotal())
                    .build();
        }).toList();
    }
}
