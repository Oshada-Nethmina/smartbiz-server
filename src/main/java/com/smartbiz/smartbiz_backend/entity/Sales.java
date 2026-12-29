package com.smartbiz.smartbiz_backend.entity;

import com.smartbiz.smartbiz_backend.enums.PaymentMethod;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.time.LocalDateTime;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Builder
public class Sales {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long salesId;

    @Enumerated(EnumType.STRING)
    @JdbcTypeCode(SqlTypes.VARCHAR)
    private PaymentMethod paymentMethod;
    private Double totalAmount;
    private LocalDateTime salesDate;


    @ManyToOne
    @JoinColumn(name = "bussiness_business_id")
    private Business business;

    @ManyToOne
    @JoinColumn(name = "customer_customer_id")
    private Customer customer;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_user_id")
    private User user;

    @OneToMany(mappedBy = "sales", cascade = CascadeType.ALL)
    private List<InvoiceItem> items;

    @CreationTimestamp
    private LocalDateTime createdAt;

}
