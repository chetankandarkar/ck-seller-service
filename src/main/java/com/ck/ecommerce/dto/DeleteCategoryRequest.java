package com.ck.ecommerce.dto;

public record DeleteCategoryRequest(
        String mobile,
        Long categoryId
) {
}