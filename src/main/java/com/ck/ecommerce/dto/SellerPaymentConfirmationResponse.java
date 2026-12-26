package com.ck.ecommerce.dto;

import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Getter
@Setter
public class SellerPaymentConfirmationResponse {

    private String mobile;
    private String name;
    private String email;
    private String paymentId;
    private String description;

    private BigDecimal registrationAmount;
    private BigDecimal monthlyAmount;
    private BigDecimal topupAmount;
    private BigDecimal additionalAmount;
    private BigDecimal totalAmount;

    private LocalDateTime paymentDate;
    private String adminConfirmation;
}