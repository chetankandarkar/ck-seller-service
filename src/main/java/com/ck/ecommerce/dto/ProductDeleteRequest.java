package com.ck.ecommerce.dto;

public record ProductDeleteRequest(
        String mobile,
        Long productId
) {}