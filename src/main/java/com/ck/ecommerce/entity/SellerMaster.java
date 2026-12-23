package com.ck.ecommerce.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "seller_master")
@Getter
@Setter
public class SellerMaster {

    @Id
    @Column(length = 15)
    private String mobile;

    @Column(nullable = false, length = 150)
    private String name;

    @Column(length = 150)
    private String email;
    
    @Column(name = "shop_name")
    private String shopName;

    @Column(name = "password_hash", nullable = false)
    private String passwordHash;

    @Column(name = "total_products")
    private Integer totalProducts;

    @Column(name = "registration_amount")
    private BigDecimal registrationAmount;

    @Column(name = "monthly_payable_amount")
    private BigDecimal monthlyPayableAmount;
//    
//    @Column(name = "monthly_pending_amount")
//    private BigDecimal monthlyPendingAmount;

    @Column(name = "topup_amount")
    private BigDecimal topupAmount;
    
    @Column(name = "additional_amount")
    private BigDecimal additionalAmount;
    
    @Column(name = "total_payable_amount")
    private BigDecimal totalPayableAmount;
    
    @Column(name = "last_payment_date")
    private LocalDateTime lastPaymentDate;
    
    @Column(name = "plan_expiry_date")
    private LocalDateTime planExpiryDate;
    
    @Column(name = "payment_history", columnDefinition = "TEXT")
    private String paymentHistory;

    @Column(name = "seller_status")
    private String sellerStatus;

    @Column(name = "created_at")
    private LocalDateTime createdAt;

    @Column(name = "updated_at")
    private LocalDateTime updatedAt;
    
    @Column(name = "last_login_date")
    private LocalDateTime lastLoginDate;

    @PrePersist
    public void beforeSave() {
        LocalDateTime now = LocalDateTime.now();
        createdAt = now;
        updatedAt = now;
    }

    // Generate getters and setters
}