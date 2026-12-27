
package com.ck.ecommerce.dto;

import java.math.BigDecimal;

public record SellerPaymentRejectionResponse(

        String paymentId,
        String mobile,
        String description,
        BigDecimal amount,
        String adminConfirmation,
        String sellerStatus

) {}
