package com.ck.ecommerce.service;

import java.io.IOException;
import java.util.List;

import org.springframework.web.multipart.MultipartFile;

import com.ck.ecommerce.dto.ProductDetailsResponse;
import com.ck.ecommerce.dto.ProductListResponse;

public interface ProductService {

	boolean checkAddProductEligibility(String mobile);

	ProductDetailsResponse addProduct(String mobile, String productName, String sellingPrice, String description,
			Long categoryId, Integer stockQuantity, MultipartFile productImage) throws IOException;

	List<ProductListResponse> getProductList(String mobile);

	ProductDetailsResponse getProductDetails(String mobile, Long productId);

	ProductDetailsResponse updateProduct(String mobile, Long productId, String productName, String sellingPrice,
			String description, Long categoryId, Integer stockQuantity, MultipartFile productImage) throws IOException;

	boolean deleteProduct(String mobile, Long productId);
}