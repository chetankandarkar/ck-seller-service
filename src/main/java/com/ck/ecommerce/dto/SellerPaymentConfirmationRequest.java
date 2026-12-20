package com.ck.ecommerce.dto;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class SellerPaymentConfirmationRequest {

    private String mobile;
    private String paymentId;
}