package com.ck.ecommerce.dto;

public record SellerOnboardRequest(
        String mobile,
        Integer totalProducts
) {}
