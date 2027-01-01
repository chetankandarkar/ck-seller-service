package com.ck.ecommerce.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record ProductDetailsResponse(

		Long productId, String sellerMobile, String productName, BigDecimal sellingPrice, String description,
		Long categoryId, String productImage, Integer stockQuantity, String productStatus, LocalDateTime createdAt,
		LocalDateTime updatedAt) {
}
