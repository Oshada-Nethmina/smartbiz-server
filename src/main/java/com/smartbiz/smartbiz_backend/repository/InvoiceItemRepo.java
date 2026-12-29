package com.smartbiz.smartbiz_backend.repository;

import com.smartbiz.smartbiz_backend.entity.InvoiceItem;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.List;

public interface InvoiceItemRepo extends JpaRepository<InvoiceItem,Long> {
    List<InvoiceItem> findBySalesSalesId(Long salesId);

    @Query("""
            SELECT i.product.category, SUM(i.subtotal)
            FROM InvoiceItem i
            WHERE i.sales.business.businessId = :businessId
            AND i.sales.salesDate >= :start AND i.sales.salesDate < :end
            GROUP BY i.product.category
            ORDER BY SUM(i.subtotal) DESC
            """)
    List<Object[]> sumByCategory(@Param("businessId") Long businessId,
                                 @Param("start") LocalDateTime start,
                                 @Param("end") LocalDateTime end);
}
