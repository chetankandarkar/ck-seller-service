package com.ck.ecommerce.service.impl;

import java.io.IOException;

import java.math.BigDecimal;

import java.net.URI;

import java.util.Locale;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.ck.ecommerce.dto.ShopDetailsRequest;
import com.ck.ecommerce.dto.ShopDetailsResponse;

import com.ck.ecommerce.entity.ShopMaster;

import com.ck.ecommerce.enums.PaymentMethod;

import com.ck.ecommerce.repository.SellerMasterRepository;
import com.ck.ecommerce.repository.ShopMasterRepository;

import com.ck.ecommerce.service.CloudinaryService;
import com.ck.ecommerce.service.ImageProcessingService;
import com.ck.ecommerce.service.ShopService;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class ShopServiceImpl implements ShopService {

	private final ShopMasterRepository shopMasterRepository;

	private final SellerMasterRepository sellerMasterRepository;

	private final ImageProcessingService imageProcessingService;

	private final CloudinaryService cloudinaryService;

	// =====================================================
	// ADD SHOP DETAILS
	// =====================================================

	@Override
	@Transactional(rollbackFor = IOException.class)
	public ShopDetailsResponse addShopDetails(ShopDetailsRequest request) throws IOException {

		validateMobile(request.getMobile());

		String mobile = request.getMobile().trim();

		// Validate seller and acquire lock
		sellerMasterRepository.findByMobileForUpdate(mobile)
				.orElseThrow(() -> new IllegalArgumentException("Seller mobile number not found"));

		// Check shop already exists
		if (shopMasterRepository.existsById(mobile)) {

			throw new IllegalArgumentException("Shop details already exist. Please update shop details");
		}

		// Validate shop name
		String displayShopName = validateShopName(request.getShopName());

		// Convert spaces to hyphens for seller_master
		String normalizedShopName = displayShopName.replaceAll(" +", "-");

		// Check duplicate shop name
		if (sellerMasterRepository.existsByShopNameIgnoreCaseAndDifferentMobile(normalizedShopName, mobile)) {

			throw new IllegalArgumentException("Shop name is already taken");
		}

		// Validate remaining details
		PaymentMethod paymentMethod = validateShopDetails(request);

		// Banner mandatory during add
		if (request.getBannerImage() == null || request.getBannerImage().isEmpty()) {

			throw new IllegalArgumentException("Banner image is required");
		}

		// Process image
		byte[] processedImage = imageProcessingService.processBanner(request.getBannerImage());

		// Upload image to Cloudinary
		String bannerUrl = cloudinaryService.uploadSellerBanner(mobile, processedImage);

		// Create shop
		ShopMaster shop = new ShopMaster();

		shop.setSellerMobile(mobile);

		shop.setShopName(displayShopName);

		shop.setBannerImage(bannerUrl);

		setShopDetails(shop, request, paymentMethod);

		// Save shop
		shopMasterRepository.saveAndFlush(shop);

		// Update seller name and flag only if first time
		int updated = sellerMasterRepository.updateFirstShopDetails(mobile, normalizedShopName);

		// If flag was already Y, update name only if changed
		if (updated == 0) {

			sellerMasterRepository.updateSellerShopName(mobile, normalizedShopName);
		}

		return mapToResponse(shop);
	}

	// =====================================================
	// UPDATE SHOP DETAILS
	// =====================================================

	@Override
	@Transactional(rollbackFor = IOException.class)
	public ShopDetailsResponse updateShopDetails(ShopDetailsRequest request) throws IOException {

		validateMobile(request.getMobile());

		String mobile = request.getMobile().trim();

		// Validate seller and acquire lock
		sellerMasterRepository.findByMobileForUpdate(mobile)
				.orElseThrow(() -> new IllegalArgumentException("Seller mobile number not found"));

		// Check existing shop
		ShopMaster shop = shopMasterRepository.findById(mobile).orElseThrow(
				() -> new IllegalArgumentException("Shop details not found. Please add shop details first"));

		// Validate shop name
		String displayShopName = validateShopName(request.getShopName());

		String normalizedShopName = displayShopName.replaceAll(" +", "-");

		// Check duplicate name excluding current seller
		if (sellerMasterRepository.existsByShopNameIgnoreCaseAndDifferentMobile(normalizedShopName, mobile)) {

			throw new IllegalArgumentException("Shop name is already taken");
		}

		// Validate remaining details
		PaymentMethod paymentMethod = validateShopDetails(request);

		// Banner optional during update
		if (request.getBannerImage() != null && !request.getBannerImage().isEmpty()) {

			byte[] processedImage = imageProcessingService.processBanner(request.getBannerImage());

			// Replace existing Cloudinary image
			String newBannerUrl = cloudinaryService.uploadSellerBanner(mobile, processedImage);

			shop.setBannerImage(newBannerUrl);
		}

		// Update shop details
		shop.setShopName(displayShopName);

		setShopDetails(shop, request, paymentMethod);

		shopMasterRepository.saveAndFlush(shop);

		// Update seller_master only when name changes
		sellerMasterRepository.updateSellerShopName(mobile, normalizedShopName);

		// Do not update is_shop_details again

		return mapToResponse(shop);
	}

	// =====================================================
	// VALIDATE MOBILE
	// =====================================================

	private void validateMobile(String mobile) {

		if (mobile == null || mobile.isBlank()) {

			throw new IllegalArgumentException("Seller mobile number is required");
		}

		if (!mobile.trim().matches("^[0-9]{10}$")) {

			throw new IllegalArgumentException("Seller mobile number must be 10 digits");
		}
	}

	// =====================================================
	// VALIDATE SHOP NAME
	// =====================================================

	private String validateShopName(String shopName) {

		if (shopName == null || shopName.isBlank()) {

			throw new IllegalArgumentException("Shop name is required");
		}

		// Remove leading and trailing spaces
		shopName = shopName.trim();

		// Validate allowed characters
		if (!shopName.matches("^[a-zA-Z0-9]+( +[a-zA-Z0-9]+)*$")) {

			throw new IllegalArgumentException("Shop name can contain only letters, numbers and spaces");
		}

		// Same maximum as seller_master
		if (shopName.length() > 150) {

			throw new IllegalArgumentException("Shop name cannot exceed 150 characters");
		}

		return shopName;
	}

	// =====================================================
	// VALIDATE SHOP DETAILS
	// =====================================================

	private PaymentMethod validateShopDetails(ShopDetailsRequest request) {

		// Validate about us
		if (request.getAboutUs() == null || request.getAboutUs().isBlank()) {

			throw new IllegalArgumentException("About us is required");
		}

		// Validate payment method
		if (request.getPaymentMethod() == null || request.getPaymentMethod().isBlank()) {

			throw new IllegalArgumentException("Payment method is required");
		}

		PaymentMethod paymentMethod;

		try {

			paymentMethod = PaymentMethod.valueOf(request.getPaymentMethod().trim().toUpperCase(Locale.ROOT));

		} catch (IllegalArgumentException e) {

			throw new IllegalArgumentException(
					"Invalid payment method. Allowed values: " + "UPI, PAYMENT_LINK, WHATSAPP");
		}

		// Validate selected payment method
		switch (paymentMethod) {

		case UPI -> validateUpiId(request.getUpiId());

		case PAYMENT_LINK -> validatePaymentUrl(request.getPaymentUrl());

		case WHATSAPP -> validateWhatsappNumber(request.getWhatsappNumber());
		}

		// Validate shipping charges
		if (request.getShippingCharges() != null && request.getShippingCharges().compareTo(BigDecimal.ZERO) < 0) {

			throw new IllegalArgumentException("Shipping charges cannot be negative");
		}

		return paymentMethod;
	}

	// =====================================================
	// VALIDATE UPI ID
	// =====================================================

	private void validateUpiId(String upiId) {

		if (upiId == null || upiId.isBlank()) {

			throw new IllegalArgumentException("UPI ID is required");
		}

		upiId = upiId.trim();

		if (upiId.length() > 150 || !upiId.matches("^[a-zA-Z0-9._-]+@[a-zA-Z0-9.-]+$")) {

			throw new IllegalArgumentException("Invalid UPI ID");
		}
	}

	// =====================================================
	// VALIDATE PAYMENT URL
	// =====================================================

	private void validatePaymentUrl(String paymentUrl) {

		if (paymentUrl == null || paymentUrl.isBlank()) {

			throw new IllegalArgumentException("Payment link is required");
		}

		try {

			URI uri = URI.create(paymentUrl.trim());

			if (!"https".equalsIgnoreCase(uri.getScheme()) || uri.getHost() == null || uri.getHost().isBlank()
					|| uri.getUserInfo() != null) {

				throw new IllegalArgumentException();
			}

		} catch (IllegalArgumentException e) {

			throw new IllegalArgumentException("Invalid payment link. HTTPS URL is required");
		}
	}

	// =====================================================
	// VALIDATE WHATSAPP NUMBER
	// =====================================================

	private void validateWhatsappNumber(String whatsappNumber) {

		if (whatsappNumber == null || whatsappNumber.isBlank()) {

			throw new IllegalArgumentException("WhatsApp number is required");
		}

		if (!whatsappNumber.trim().matches("^[0-9]{10}$")) {

			throw new IllegalArgumentException("WhatsApp number must be 10 digits");
		}
	}

	// =====================================================
	// SET SHOP DETAILS
	// =====================================================

	private void setShopDetails(ShopMaster shop, ShopDetailsRequest request, PaymentMethod paymentMethod) {

		shop.setAboutUs(request.getAboutUs().trim());

		shop.setPaymentMethod(paymentMethod);

		// Clear previous payment details
		shop.setUpiId(null);

		shop.setPaymentUrl(null);

		shop.setWhatsappNumber(null);

		// Set selected payment method details
		switch (paymentMethod) {

		case UPI -> shop.setUpiId(request.getUpiId().trim());

		case PAYMENT_LINK -> shop.setPaymentUrl(request.getPaymentUrl().trim());

		case WHATSAPP -> shop.setWhatsappNumber(request.getWhatsappNumber().trim());
		}

		// Default shipping charges
		BigDecimal shippingCharges = request.getShippingCharges();

		if (shippingCharges == null) {

			shippingCharges = BigDecimal.ZERO;
		}

		shop.setShippingCharges(shippingCharges.setScale(2, java.math.RoundingMode.HALF_UP));

		// Optional fields
		shop.setSellerNote(request.getSellerNote());

		shop.setSellerRemark(request.getSellerRemark());
	}

	// =====================================================
	// MAP ENTITY TO RESPONSE
	// =====================================================

	private ShopDetailsResponse mapToResponse(ShopMaster shop) {

		return new ShopDetailsResponse(

				shop.getSellerMobile(),

				shop.getShopName(),

				shop.getBannerImage(),

				shop.getAboutUs(),

				shop.getPaymentMethod(),

				shop.getUpiId(),

				shop.getPaymentUrl(),

				shop.getWhatsappNumber(),

				shop.getShippingCharges(),

				shop.getSellerNote(),

				shop.getSellerRemark()

		);
	}

	@Override
	@Transactional(readOnly = true)
	public ShopDetailsResponse getShopDetails(String mobile) {

		// Validate mobile
		validateMobile(mobile);

		String sellerMobile = mobile.trim();

		// Validate seller
		sellerMasterRepository.findById(sellerMobile)
				.orElseThrow(() -> new IllegalArgumentException("Seller mobile number not found"));

		// Fetch shop details
		ShopMaster shop = shopMasterRepository.findById(sellerMobile)
				.orElseThrow(() -> new IllegalArgumentException("Shop details not found"));

		// Map entity to response
		return mapToResponse(shop);
	}
}