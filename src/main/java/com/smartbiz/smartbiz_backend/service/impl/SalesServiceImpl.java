package com.smartbiz.smartbiz_backend.service.impl;

import com.smartbiz.smartbiz_backend.dto.SalesItemRequest;
import com.smartbiz.smartbiz_backend.dto.ChartDataPoint;
import org.springframework.transaction.annotation.Transactional;
import com.smartbiz.smartbiz_backend.security.AccessGuard;
import com.smartbiz.smartbiz_backend.dto.*;
import com.smartbiz.smartbiz_backend.entity.*;
import com.smartbiz.smartbiz_backend.repository.*;
import com.smartbiz.smartbiz_backend.service.SalesService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class SalesServiceImpl implements SalesService {

    private final SalesRepo salesRepo;
    private final BusinessRepo businessRepo;
    private final CustomerRepo customerRepo;
    private final ProductRepo productRepo;
    private final InvoiceItemRepo invoiceItemRepo;
    private final UserRepo userRepo;
    private final AccessGuard accessGuard;
    private final BusinessFigures businessFigures;

    @Override
    @Transactional
    public SalesResponse saveSales(SalesRequest salesRequest) {
        accessGuard.requireBusiness(salesRequest.getBusinessId());
        if (salesRequest.getItems() == null || salesRequest.getItems().isEmpty()) {
            throw new RuntimeException("Add at least one product to the sale");
        }
        Business business = businessRepo.findById(salesRequest.getBusinessId())
                .orElseThrow(() -> new RuntimeException("Business not found"));
        Customer customer = null;
        if (salesRequest.getCustomerId() != null) {
            customer = customerRepo.findById(salesRequest.getCustomerId())
                    .orElseThrow(() -> new RuntimeException("Customer not found"));
            accessGuard.requireBusiness(customer.getBusiness());
        }
        User user = accessGuard.currentUser().orElse(null);

        Sales sales = salesRepo.save(Sales.builder()
                .business(business).customer(customer).user(user)
                .paymentMethod(salesRequest.getPaymentMethod()).totalAmount(0.0)
                .salesDate(salesRequest.getSalesDate() != null ? salesRequest.getSalesDate().atStartOfDay() : LocalDateTime.now()).build());

        // Any failure below rolls back the whole sale. Totals are worked out here, not taken from the client.
        double total = 0;
        for (SalesItemRequest item : salesRequest.getItems()) {
            if (item.getProductId() == null) {
                throw new RuntimeException("Select a product for every row");
            }
            Product product = productRepo.findById(item.getProductId())
                    .orElseThrow(() -> new RuntimeException("Product not found"));
            accessGuard.requireBusiness(product.getBusiness());

            int quantity = item.getQuantity() != null ? item.getQuantity() : 0;
            double price = item.getPrice() != null ? item.getPrice() : 0;
            int stock = product.getQuantity() != null ? product.getQuantity() : 0;
            if (quantity < 1 || price < 0) {
                throw new RuntimeException("Invalid quantity or price for product: " + product.getName());
            }
            if (stock < quantity) {
                throw new RuntimeException("Not enough stock for product: " + product.getName() + " (" + stock + " left)");
            }

            double subtotal = price * quantity;
            total += subtotal;
            invoiceItemRepo.save(InvoiceItem.builder().sales(sales).product(product)
                    .quantity(quantity).price(price).subtotal(subtotal).build());
            product.setQuantity(stock - quantity);
            productRepo.save(product);
        }
        sales.setTotalAmount(total);
        salesRepo.save(sales);
        return toSalesResponse(sales);
    }

    @Override
    public SalesResponse searchSales(Long salesId) {
        Sales search = salesRepo.findById(salesId).orElseThrow(() -> new RuntimeException("Sale not found"));
        accessGuard.requireBusiness(search.getBusiness());
        return toSalesResponse(search);
    }

    @Override
    @Transactional
    public boolean deleteSales(Long salesId) {
        Sales delete = salesRepo.findById(salesId).orElseThrow(() -> new RuntimeException("Sale not found"));
        accessGuard.requireBusiness(delete.getBusiness());
        // Put the sold items back into stock
        for (InvoiceItem item : invoiceItemRepo.findBySalesSalesId(salesId)) {
            Product product = item.getProduct();
            if (product != null) {
                product.setQuantity(product.getQuantity() + item.getQuantity());
            }
        }
        salesRepo.delete(delete);
        return true;
    }

    @Override
    @Transactional
    public boolean updateSales(Long salesId, SalesRequest salesRequest) {
        // 1. Get existing sale
        Sales sales = salesRepo.findById(salesId)
                .orElseThrow(() -> new RuntimeException("Sale not found"));
        accessGuard.requireBusiness(sales.getBusiness());

        // 2. Restore OLD stock (undo previous sale)
        List<InvoiceItem> oldItems = invoiceItemRepo.findBySalesSalesId(salesId);

        for (InvoiceItem item : oldItems) {
            Product product = item.getProduct();
            if (product != null) {
                product.setQuantity(product.getQuantity() + item.getQuantity());
            }
        }

        // Save all restored products in one go (optimized)
        productRepo.saveAll(
                oldItems.stream()
                        .map(InvoiceItem::getProduct)
                        .filter(Objects::nonNull)
                        .collect(Collectors.toList())
        );

        // 3. Delete old items
        invoiceItemRepo.deleteAll(oldItems);

        // 4. Update sale details
        Customer customer = salesRequest.getCustomerId() != null
                ? customerRepo.findById(salesRequest.getCustomerId()).orElse(null)
                : null;

        User user = salesRequest.getUserId() != null
                ? userRepo.findById(salesRequest.getUserId()).orElse(null)
                : null;

        sales.setCustomer(customer);
        sales.setUser(user);
        sales.setPaymentMethod(salesRequest.getPaymentMethod());
        sales.setTotalAmount(salesRequest.getTotalAmount());

        if (salesRequest.getSalesDate() != null) {
            sales.setSalesDate(salesRequest.getSalesDate().atStartOfDay());
        }

        // 5. Save NEW items + reduce stock again
        List<Product> updatedProducts = new ArrayList<>();

        if (salesRequest.getItems() != null) {
            for (SalesItemRequest item : salesRequest.getItems()) {

                Product product = productRepo.findById(item.getProductId())
                        .orElseThrow(() -> new RuntimeException("Product not found"));

                // 🔥 Stock validation
                if (product.getQuantity() < item.getQuantity()) {
                    throw new RuntimeException(
                            "Not enough stock for product: " + product.getName()
                    );
                }

                // Save invoice item
                invoiceItemRepo.save(InvoiceItem.builder()
                        .sales(sales)
                        .product(product)
                        .quantity(item.getQuantity())
                        .price(item.getPrice())
                        .subtotal(item.getSubtotal())
                        .build());

                // Reduce stock
                product.setQuantity(product.getQuantity() - item.getQuantity());
                updatedProducts.add(product);
            }
        }

        // Save all updated products
        productRepo.saveAll(updatedProducts);

        // 6. Save updated sale
        salesRepo.save(sales);

        // 7. Return response
        return true;
    }


    @Override
    public List<SalesResponse> getAllSales() {
        List<Sales> allSales = accessGuard.isAdmin()
                ? salesRepo.findAll()
                : salesRepo.findByBusinessBusinessIdOrderBySalesDateDesc(accessGuard.currentBusinessId());
        return allSales.stream()
                .map(this::toSalesResponse)
                .toList();
    }

    @Override
    public SalesSummaryResponse getSalesSummary(Long businessId, String period) {
        accessGuard.requireBusiness(businessId);
        List<ChartDataPoint> chart = businessFigures.chart(businessId, ReportPeriod.buckets(period));
        double current = chart.get(chart.size() - 1).getRevenue();
        double previous = chart.get(chart.size() - 2).getRevenue();
        return SalesSummaryResponse.builder()
                .totalRevenue(current)
                .change(ReportPeriod.change(current, previous))
                .chartData(chart)
                .recentSales(salesRepo.findTop5ByBusinessBusinessIdOrderBySalesDateDescSalesIdDesc(businessId)
                        .stream().map(this::toSalesResponse).toList())
                .build();
    }

    private SalesResponse toSalesResponse(Sales sales) {
        List<SalesItemResponse> items = invoiceItemRepo.findBySalesSalesId(sales.getSalesId()).stream().map(i ->
                SalesItemResponse.builder().productId(i.getProduct() != null ? i.getProduct().getProductId() : null)
                        .productName(i.getProduct() != null ? i.getProduct().getName() : null)
                        .quantity(i.getQuantity()).price(i.getPrice()).subtotal(i.getSubtotal()).build()
        ).collect(Collectors.toList());

        return SalesResponse.builder().id(sales.getSalesId())
                .invoiceId(sales.getSalesId()) // an invoice is the printable view of its sale
                .customerName(sales.getCustomer() != null ? sales.getCustomer().getName() : "Walk-in")
                .paymentMethod(sales.getPaymentMethod()).salesDate(sales.getSalesDate())
                .totalAmount(sales.getTotalAmount()).items(items).createdAt(sales.getCreatedAt()).build();
    }
}
