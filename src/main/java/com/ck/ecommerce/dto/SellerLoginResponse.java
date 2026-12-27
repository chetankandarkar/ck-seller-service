package com.ck.ecommerce.dto;

public record SellerLoginResponse(
        String responseCode,
        String sellerStatus,
        String responseMessage,
        String role,
        TokenResponse tokenResponse
) {}