package com.ck.ecommerce.controller;

import java.io.IOException;
import java.util.List;

import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import com.ck.ecommerce.dto.ApiResponse;
import com.ck.ecommerce.dto.ProductDeleteRequest;
import com.ck.ecommerce.dto.ProductDetailsResponse;
import com.ck.ecommerce.dto.ProductEligibilityRequest;
import com.ck.ecommerce.dto.ProductListResponse;
import com.ck.ecommerce.service.ProductService;

import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/product")
@RequiredArgsConstructor
public class ProductController {

	private final ProductService productService;

	// 1. Check product eligibility

	@PostMapping("/check-add-product-eligibility")
	public ApiResponse<Boolean> checkAddProductEligibility(@RequestBody ProductEligibilityRequest request) {

		try {
			boolean eligible = productService.checkAddProductEligibility(request.mobile());

			return new ApiResponse<>(true, "Product eligibility checked successfully", eligible);

		} catch (Exception e) {
			return new ApiResponse<>(false, "Unable to check product eligibility", false);
		}
	}

	// 2. Add product

	@PostMapping(value = "/add-product", consumes = "multipart/form-data")
	public ApiResponse<ProductDetailsResponse> addProduct(

			@RequestParam("seller_mobile") String mobile,

			@RequestParam("product_name") String productName,

			@RequestParam("selling_price") String sellingPrice,

			@RequestParam(value = "description", required = false) String description,

			@RequestParam("category_id") Long categoryId,

			@RequestParam("stock_quantity") Integer stockQuantity,

			@RequestParam(value = "product_image", required = false) MultipartFile productImage) {

		try {
			ProductDetailsResponse response = productService.addProduct(mobile, productName, sellingPrice, description,
					categoryId, stockQuantity, productImage);

			return new ApiResponse<>(true, "Product added successfully", response);

		} catch (IllegalArgumentException e) {
			return new ApiResponse<>(false, e.getMessage(), null);

		} catch (IOException e) {
			return new ApiResponse<>(false, "Unable to process product image", null);

		} catch (Exception e) {
			return new ApiResponse<>(false, "Unable to add product", null);
		}
	}

	// 3. Get product list

	@GetMapping("/get-product-list")
	public ApiResponse<List<ProductListResponse>> getProductList(@RequestParam String mobile) {

		try {
			List<ProductListResponse> response = productService.getProductList(mobile);

			return new ApiResponse<>(true, "Product list fetched successfully", response);

		} catch (Exception e) {
			return new ApiResponse<>(false, e.getMessage(), null);
		}
	}

	// 4. Get product details

	@GetMapping("/get-product-details")
	public ApiResponse<ProductDetailsResponse> getProductDetails(

			@RequestParam String mobile,

			@RequestParam Long productId) {

		try {
			ProductDetailsResponse response = productService.getProductDetails(mobile, productId);

			return new ApiResponse<>(true, "Product details fetched successfully", response);

		} catch (Exception e) {
			return new ApiResponse<>(false, e.getMessage(), null);
		}
	}

	// 5. Update product

	@PutMapping(value = "/update-product", consumes = "multipart/form-data")
	public ApiResponse<ProductDetailsResponse> updateProduct(

			@RequestParam("seller_mobile") String mobile,

			@RequestParam("product_id") Long productId,

			@RequestParam("product_name") String productName,

			@RequestParam("selling_price") String sellingPrice,

			@RequestParam(value = "description", required = false) String description,

			@RequestParam("category_id") Long categoryId,

			@RequestParam("stock_quantity") Integer stockQuantity,

			@RequestParam(value = "product_image", required = false) MultipartFile productImage) {

		try {
			ProductDetailsResponse response = productService.updateProduct(mobile, productId, productName, sellingPrice,
					description, categoryId, stockQuantity, productImage);

			return new ApiResponse<>(true, "Product updated successfully", response);

		} catch (IllegalArgumentException e) {
			return new ApiResponse<>(false, e.getMessage(), null);

		} catch (IOException e) {
			return new ApiResponse<>(false, "Unable to process product image", null);

		} catch (Exception e) {
			return new ApiResponse<>(false, "Unable to update product", null);
		}
	}

	// 6. Delete product

	@PostMapping("/delete-product")
	public ApiResponse<Boolean> deleteProduct(@RequestBody ProductDeleteRequest request) {

		try {
			boolean deleted = productService.deleteProduct(request.mobile(), request.productId());

			return new ApiResponse<>(true, "Product deleted successfully", deleted);

		} catch (Exception e) {
			return new ApiResponse<>(false, e.getMessage(), false);
		}
	}
}