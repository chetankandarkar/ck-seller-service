package com.ck.ecommerce.dto;

import java.math.BigDecimal;

import lombok.Data;

@Data
public class SellerAmountResponse {

    private String mobile;

    private BigDecimal registrationAmount;

    private BigDecimal monthlyPayableAmount;

    private BigDecimal topupAmount;

    private BigDecimal additionalAmount;

    private BigDecimal totalPayableAmount;

}