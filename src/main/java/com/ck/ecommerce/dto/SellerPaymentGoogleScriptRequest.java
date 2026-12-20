package com.ck.ecommerce.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;

import java.math.BigDecimal;

@Getter
@AllArgsConstructor
public class SellerPaymentGoogleScriptRequest {

    private String mobile;
    private String email;

    private String seller_name;
    private String payment_id;

    private BigDecimal total_amount;
}