package com.ck.ecommerce.event;

import java.math.BigDecimal;

public record SellerOnboardEvent(
        String name,
        String mobile,
        String email,
        String temporaryPassword,
        Integer totalProducts,
        BigDecimal registrationAmount,
        BigDecimal monthlyPayableAmount,
        BigDecimal totalPayableAmount,
        String ecommerceUrl
) {}