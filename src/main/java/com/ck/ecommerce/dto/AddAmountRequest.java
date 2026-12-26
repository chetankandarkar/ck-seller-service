package com.ck.ecommerce.dto;

import java.math.BigDecimal;

import com.ck.ecommerce.enums.AmountType;

import lombok.Data;

@Data
public class AddAmountRequest {

    private String mobile;

    private AmountType amountType;

    private BigDecimal amount;

}