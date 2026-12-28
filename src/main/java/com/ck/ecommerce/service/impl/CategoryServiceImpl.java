package com.ck.ecommerce.service.impl;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.ck.ecommerce.dto.AddCategoryRequest;
import com.ck.ecommerce.dto.CategoryCacheDto;
import com.ck.ecommerce.dto.DeleteCategoryRequest;
import com.ck.ecommerce.entity.CategoryMaster;
import com.ck.ecommerce.repository.CategoryMasterRepository;
import com.ck.ecommerce.repository.ProductMasterRepository;
import com.ck.ecommerce.repository.SellerMasterRepository;
import com.ck.ecommerce.service.CategoryCacheService;
import com.ck.ecommerce.service.CategoryService;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class CategoryServiceImpl implements CategoryService {

	private final CategoryMasterRepository categoryMasterRepository;

	private final ProductMasterRepository productMasterRepository;

	private final SellerMasterRepository sellerMasterRepository;

	private final CategoryCacheService categoryCacheService;

	@Override
	@Transactional
	public CategoryCacheDto addCategory(AddCategoryRequest request) {

		if (request == null || request.mobile() == null || request.mobile().isBlank()) {

			throw new IllegalArgumentException("Seller mobile number is required");
		}

		if (request.categoryName() == null || request.categoryName().isBlank()) {

			throw new IllegalArgumentException("Category name is required");
		}

		String mobile = request.mobile().trim();
		String categoryName = request.categoryName().trim();

		// Validate and lock seller
		sellerMasterRepository.findByMobileForUpdate(mobile)
				.orElseThrow(() -> new IllegalArgumentException("Seller mobile number not found"));

		// Check duplicate category
		if (categoryMasterRepository.findBySellerMobileAndCategoryNameIgnoreCase(mobile, categoryName).isPresent()) {

			throw new IllegalArgumentException("Category already exists");
		}

		// Check existing category count
		long categoryCount = categoryMasterRepository.countBySellerMobile(mobile);

		// Create category
		CategoryMaster category = new CategoryMaster();

		category.setSellerMobile(mobile);
		category.setCategoryName(categoryName);

		CategoryMaster savedCategory = categoryMasterRepository.save(category);

		// Set flag only when adding first category
		if (categoryCount == 0) {

			sellerMasterRepository.markCategoryAdded(mobile);
		}

		// Refresh Redis for this seller
		categoryCacheService.refreshSellerCategory(mobile);

		return new CategoryCacheDto(savedCategory.getCategoryId(), savedCategory.getCategoryName());
	}

	@Override
	@Transactional(readOnly = true)
	public List<CategoryCacheDto> getCategories(String mobile) {

		if (mobile == null || mobile.isBlank()) {

			throw new IllegalArgumentException("Seller mobile number is required");
		}

		String sellerMobile = mobile.trim();

		sellerMasterRepository.findById(sellerMobile)
				.orElseThrow(() -> new IllegalArgumentException("Seller mobile number not found"));

		// Redis first, DB fallback
		return categoryCacheService.getSellerCategory(sellerMobile);
	}

	@Override
	@Transactional
	public void deleteCategory(DeleteCategoryRequest request) {

		if (request == null || request.mobile() == null || request.mobile().isBlank()) {

			throw new IllegalArgumentException("Seller mobile number is required");
		}

		if (request.categoryId() == null) {

			throw new IllegalArgumentException("Category ID is required");
		}

		String mobile = request.mobile().trim();

		// Validate and lock seller
		sellerMasterRepository.findByMobileForUpdate(mobile)
				.orElseThrow(() -> new IllegalArgumentException("Seller mobile number not found"));

		// Validate category belongs to seller
		CategoryMaster category = categoryMasterRepository.findByCategoryIdAndSellerMobile(request.categoryId(), mobile)
				.orElseThrow(() -> new IllegalArgumentException("Category not found for this seller"));

		// Check seller category count
		long categoryCount = categoryMasterRepository.countBySellerMobile(mobile);

		// Do not allow deletion of last category
		if (categoryCount <= 1) {

			throw new IllegalArgumentException("Add atleast one new category to delete this category");
		}

		// Check whether products are using this category
		List<String> productNames = productMasterRepository.findProductNamesByCategory(mobile, request.categoryId());

		if (!productNames.isEmpty()) {

			throw new IllegalArgumentException("Category cannot be deleted. "
					+ "The following products are using this category: " + String.join(", ", productNames));
		}

		// Delete category
		categoryMasterRepository.delete(category);

		// Refresh Redis after deletion
		categoryCacheService.refreshSellerCategory(mobile);
	}
}