package com.ck.ecommerce.dto;

import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;

@Getter
@Setter
public class SellerPaymentDetailsResponse {

    private String mobile;
    private String email;
    private String name;
    private Integer totalProducts;
    private BigDecimal registrationAmount;
    private BigDecimal monthlyPayableAmount;
    private BigDecimal totalPayableAmount;
}