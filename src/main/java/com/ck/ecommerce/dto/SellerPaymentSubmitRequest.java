package com.ck.ecommerce.dto;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class SellerPaymentSubmitRequest {

    private String mobile;

    private Amount amount;

    private String payment_status;
}