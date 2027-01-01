package com.ck.ecommerce.service;

import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Service
@RequiredArgsConstructor
@Slf4j
public class ProductImageDeletionService {

	private final CloudinaryService cloudinaryService;

	@Async
	public void deleteProductImage(String mobile, Long productId) {

		try {
			cloudinaryService.deleteSellerProductImage(mobile, productId);

		} catch (Exception e) {
			log.error("Unable to delete Cloudinary product image: {}", productId, e);
		}
	}
}