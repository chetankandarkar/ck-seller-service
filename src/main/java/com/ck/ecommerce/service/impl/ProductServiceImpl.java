
package com.ck.ecommerce.service.impl;

import java.io.IOException;
import java.math.BigDecimal;
import java.util.EnumSet;
import java.util.List;
import java.util.Set;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import com.ck.ecommerce.dto.ProductDetailsResponse;
import com.ck.ecommerce.dto.ProductListResponse;
import com.ck.ecommerce.entity.ProductMaster;
import com.ck.ecommerce.entity.SellerMaster;
import com.ck.ecommerce.enums.ProductStatus;
import com.ck.ecommerce.enums.SellerLoginStatus;
import com.ck.ecommerce.repository.CategoryMasterRepository;
import com.ck.ecommerce.repository.ProductMasterRepository;
import com.ck.ecommerce.repository.SellerMasterRepository;
import com.ck.ecommerce.service.CloudinaryService;
import com.ck.ecommerce.service.ProductImageDeletionService;
import com.ck.ecommerce.service.ProductImageService;
import com.ck.ecommerce.service.ProductService;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class ProductServiceImpl implements ProductService {

	private final SellerMasterRepository sellerMasterRepository;
	private final ProductMasterRepository productMasterRepository;
	private final CategoryMasterRepository categoryMasterRepository;
	private final ProductImageService productImageService;
	private final CloudinaryService cloudinaryService;
	private final ProductImageDeletionService productImageDeletionService;

	private static final Set<SellerLoginStatus> ACTIVE_STATUSES = EnumSet.of(SellerLoginStatus.ACTIVE,
			SellerLoginStatus.TOPUP_AMOUNT_PENDING, SellerLoginStatus.TOPUP_AMOUNT_CONFIRMATION_PENDING,
			SellerLoginStatus.MONTHLY_PAYMENT_DUE, SellerLoginStatus.ADDITIONAL_AMOUNT_PENDING,
			SellerLoginStatus.ADDITIONAL_AMOUNT_CONFIRMATION_PENDING);

	@Override
	@Transactional(readOnly = true)
	public boolean checkAddProductEligibility(String mobile) {

		if (mobile == null || mobile.isBlank()) {
			return false;
		}

		SellerMaster seller = sellerMasterRepository.findById(mobile.trim()).orElse(null);

		return seller != null && isSellerEligible(seller);
	}

	private boolean isSellerEligible(SellerMaster seller) {

		SellerLoginStatus status = SellerLoginStatus.fromSellerStatus(seller.getSellerStatus());

		if (!ACTIVE_STATUSES.contains(status)) {
			return false;
		}

		if (!"Y".equalsIgnoreCase(seller.getIsCategoryAdded())) {
			return false;
		}

		if (!"Y".equalsIgnoreCase(seller.getIsShopDetails())) {
			return false;
		}

		long existingProducts = productMasterRepository.countBySellerMobileAndIsDeletedFalse(seller.getMobile());

		Integer totalProducts = seller.getTotalProducts();

		return totalProducts != null && totalProducts > existingProducts;
	}

	@Override
	@Transactional
	public ProductDetailsResponse addProduct(String mobile, String productName, String sellingPrice, String description,
			Long categoryId, Integer stockQuantity, MultipartFile productImage) throws IOException {

		mobile = validateMobile(mobile);

		SellerMaster seller = sellerMasterRepository.findByMobileForUpdate(mobile)
				.orElseThrow(() -> new IllegalArgumentException("Seller mobile number not found"));

		if (!isSellerEligible(seller)) {
			throw new IllegalArgumentException("Seller is not eligible to add product");
		}

		validateProductFields(productName, sellingPrice, categoryId, stockQuantity);

		validateCategory(mobile, categoryId);

		ProductMaster product = new ProductMaster();

		product.setSellerMobile(mobile);
		product.setProductName(productName.trim());
		product.setSellingPrice(new BigDecimal(sellingPrice.trim()));
		product.setDescription(description);
		product.setCategoryId(categoryId);
		product.setStockQuantity(stockQuantity);
		product.setProductStatus(ProductStatus.ACTIVE.name());
		product.setIsDeleted(false);

		// Save first to generate product ID.
		product = productMasterRepository.saveAndFlush(product);

		if (productImage != null && !productImage.isEmpty()) {

			byte[] processedImage = productImageService.processImage(productImage);

			String imageUrl = cloudinaryService.uploadSellerProductImage(mobile, product.getProductId(),
					processedImage);

			product.setProductImage(imageUrl);

			product = productMasterRepository.saveAndFlush(product);
		}

		return mapToResponse(product);
	}

	@Override
	@Transactional(readOnly = true)
	public List<ProductListResponse> getProductList(String mobile) {

		mobile = validateMobile(mobile);

		if (!sellerMasterRepository.existsById(mobile)) {
			throw new IllegalArgumentException("Seller mobile number not found");
		}

		return productMasterRepository.findBySellerMobileAndIsDeletedFalseOrderByCreatedAtDesc(mobile).stream()
				.map(product -> new ProductListResponse(product.getProductId(), product.getProductName())).toList();
	}

	@Override
	@Transactional(readOnly = true)
	public ProductDetailsResponse getProductDetails(String mobile, Long productId) {

		mobile = validateMobile(mobile);

		ProductMaster product = findProduct(mobile, productId);

		return mapToResponse(product);
	}

	@Override
	@Transactional
	public ProductDetailsResponse updateProduct(String mobile, Long productId, String productName, String sellingPrice,
			String description, Long categoryId, Integer stockQuantity, MultipartFile productImage) throws IOException {

		mobile = validateMobile(mobile);

		validateProductFields(productName, sellingPrice, categoryId, stockQuantity);

		validateCategory(mobile, categoryId);

		ProductMaster product = findProduct(mobile, productId);

		product.setProductName(productName.trim());
		product.setSellingPrice(new BigDecimal(sellingPrice.trim()));
		product.setDescription(description);
		product.setCategoryId(categoryId);
		product.setStockQuantity(stockQuantity);

		// Overwrite the same Cloudinary public ID synchronously.
		if (productImage != null && !productImage.isEmpty()) {

			byte[] processedImage = productImageService.processImage(productImage);

			String newImageUrl = cloudinaryService.uploadSellerProductImage(mobile, productId, processedImage);

			product.setProductImage(newImageUrl);
		}

		product = productMasterRepository.saveAndFlush(product);

		return mapToResponse(product);
	}

	@Override
	@Transactional
	public boolean deleteProduct(String mobile, Long productId) {

		mobile = validateMobile(mobile);

		ProductMaster product = findProduct(mobile, productId);

		String oldImageUrl = product.getProductImage();

		// Soft delete.
		product.setIsDeleted(true);

		productMasterRepository.save(product);

		if (oldImageUrl != null && !oldImageUrl.isBlank()) {
			productImageDeletionService.deleteProductImage(mobile, productId);
		}

		return true;
	}

	private void validateCategory(String mobile, Long categoryId) {

		boolean categoryExists = categoryMasterRepository.existsByCategoryIdAndSellerMobile(categoryId, mobile);

		if (!categoryExists) {
			throw new IllegalArgumentException("Invalid category for this seller");
		}
	}

	private void validateProductFields(String productName, String sellingPrice, Long categoryId,
			Integer stockQuantity) {

		if (productName == null || productName.isBlank()) {
			throw new IllegalArgumentException("Product name is mandatory");
		}

		if (productName.trim().length() > 100) {
			throw new IllegalArgumentException("Product name cannot exceed 100 characters");
		}

		if (sellingPrice == null || sellingPrice.isBlank()) {
			throw new IllegalArgumentException("Selling price is mandatory");
		}

		BigDecimal price;

		try {
			price = new BigDecimal(sellingPrice.trim());
		} catch (NumberFormatException e) {
			throw new IllegalArgumentException("Invalid selling price");
		}

		if (price.compareTo(BigDecimal.ZERO) < 0 || price.scale() > 2 || price.precision() > 12) {

			throw new IllegalArgumentException("Selling price must be a valid non-negative amount");
		}

		if (categoryId == null) {
			throw new IllegalArgumentException("Category ID is mandatory");
		}

		if (stockQuantity == null || stockQuantity < 0) {
			throw new IllegalArgumentException("Stock quantity must be zero or greater");
		}
	}

	private String validateMobile(String mobile) {

		if (mobile == null || !mobile.trim().matches("\\d{10}")) {
			throw new IllegalArgumentException("Valid 10 digit mobile number is required");
		}

		return mobile.trim();
	}

	private ProductMaster findProduct(String mobile, Long productId) {

		if (productId == null || productId <= 0) {
			throw new IllegalArgumentException("Valid product ID is required");
		}

		return productMasterRepository.findByProductIdAndSellerMobileAndIsDeletedFalse(productId, mobile)
				.orElseThrow(() -> new IllegalArgumentException("Product not found"));
	}

	private ProductDetailsResponse mapToResponse(ProductMaster product) {

		return new ProductDetailsResponse(product.getProductId(), product.getSellerMobile(), product.getProductName(),
				product.getSellingPrice(), product.getDescription(), product.getCategoryId(), product.getProductImage(),
				product.getStockQuantity(), product.getProductStatus(), product.getCreatedAt(), product.getUpdatedAt());
	}
}