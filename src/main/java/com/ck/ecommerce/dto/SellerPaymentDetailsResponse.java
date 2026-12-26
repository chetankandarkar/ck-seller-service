package com.ck.ecommerce.dto;

import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;

import com.fasterxml.jackson.annotation.JsonPropertyOrder;

@Getter
@Setter
@JsonPropertyOrder({
    "mobile",
    "email",
    "name",
    "totalProducts",
    "registrationAmount",
    "monthlyPayableAmount",
    "topUpAmount",
    "additionalAmount",
    "totalPayableAmount"
})
public class SellerPaymentDetailsResponse {

    private String mobile;
    private String email;
    private String name;
    private Integer totalProducts;
    private BigDecimal registrationAmount;
    private BigDecimal monthlyPayableAmount;
    private BigDecimal topUpAmount;
    private BigDecimal additionalAmount;
    private BigDecimal totalPayableAmount;
}