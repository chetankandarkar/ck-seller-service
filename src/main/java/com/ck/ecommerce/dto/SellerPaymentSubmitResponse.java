package com.ck.ecommerce.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@AllArgsConstructor
public class SellerPaymentSubmitResponse {

    private String paymentId;

    private String mobile;

    private Amount amount;

    private String sellerStatus;

    private String adminUpiId;
}