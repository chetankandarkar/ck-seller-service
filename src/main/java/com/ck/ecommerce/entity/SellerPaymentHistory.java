package com.ck.ecommerce.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "seller_payment_history")
@Getter
@Setter
public class SellerPaymentHistory {

    @Id
    @Column(name = "payment_id", length = 16, nullable = false)
    private String paymentId;

    @Column(nullable = false, length = 15)
    private String mobile;

    @Column(nullable = false, length = 150)
    private String name;

    @Column(length = 150)
    private String email;

    @Column(columnDefinition = "TEXT")
    private String description;

    @Column(name = "registration_amount", precision = 12, scale = 2)
    private BigDecimal registrationAmount;

    @Column(name = "monthly_amount", precision = 12, scale = 2)
    private BigDecimal monthlyAmount;

    @Column(name = "topup_amount", precision = 12, scale = 2)
    private BigDecimal topupAmount;
    
    @Column(name = "additional_amount", precision = 12, scale = 2)
    private BigDecimal additionalAmount;

    @Column(name = "total_amount", precision = 12, scale = 2)
    private BigDecimal totalAmount;

    @Column(name = "payment_date")
    private LocalDateTime paymentDate;

    @Column(name = "admin_confirmation", length = 30)
    private String adminConfirmation;
    
    @Column(name = "bill_sent_count")
    private Integer billSentCount = 0;

    @PrePersist
    public void beforeSave() {

        if (paymentDate == null) {
            paymentDate = LocalDateTime.now();
        }

        if (adminConfirmation == null) {
            adminConfirmation = "PENDING";
        }
    }
}