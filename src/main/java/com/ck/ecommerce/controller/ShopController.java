package com.ck.ecommerce.controller;

import java.io.IOException;
import java.math.BigDecimal;

import org.springframework.http.MediaType;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import com.ck.ecommerce.dto.ApiResponse;
import com.ck.ecommerce.dto.ShopDetailsRequest;
import com.ck.ecommerce.dto.ShopDetailsResponse;
import com.ck.ecommerce.service.ShopService;
import com.ck.ecommerce.util.JwtValidationUtil;

import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/shop")
@RequiredArgsConstructor
public class ShopController {

	private final ShopService shopService;
	private final JwtValidationUtil jwtValidationUtil;

	// =====================================================
	// ADD SHOP DETAILS
	// =====================================================

	@PostMapping(value = "/add-shop-details", consumes = MediaType.MULTIPART_FORM_DATA_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
	public ApiResponse<ShopDetailsResponse> addShopDetails(

			@RequestParam("mobile") String mobile,

			@RequestParam("shop_name") String shopName,

			@RequestParam("banner_image") MultipartFile bannerImage,

			@RequestParam("about_us") String aboutUs,

			@RequestParam("payment_method") String paymentMethod,

			@RequestParam(value = "upi_id", required = false) String upiId,

			@RequestParam(value = "payment_url", required = false) String paymentUrl,

			@RequestParam(value = "whatsapp_number", required = false) String whatsappNumber,

			@RequestParam(value = "shipping_charges", required = false) BigDecimal shippingCharges,

			@RequestParam(value = "seller_note", required = false) String sellerNote,

			@RequestParam(value = "seller_remark", required = false) String sellerRemark,
			@AuthenticationPrincipal Jwt jwt) {

		try {

			jwtValidationUtil.validateSellerMobile(jwt, mobile);

			ShopDetailsRequest request = createRequest(mobile, shopName, bannerImage, aboutUs, paymentMethod, upiId,
					paymentUrl, whatsappNumber, shippingCharges, sellerNote, sellerRemark);

			return new ApiResponse<>(true, "Shop details added successfully", shopService.addShopDetails(request));

		} catch (IllegalArgumentException e) {

			return new ApiResponse<>(false, e.getMessage(), null);

		} catch (IOException e) {

			return new ApiResponse<>(false, "Banner image processing or upload failed", null);

		} catch (Exception e) {

			return new ApiResponse<>(false, "Failed to add shop details", null);
		}
	}

	// =====================================================
	// UPDATE SHOP DETAILS
	// =====================================================

	@PutMapping(value = "/update-shop-details", consumes = MediaType.MULTIPART_FORM_DATA_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
	public ApiResponse<ShopDetailsResponse> updateShopDetails(

			@RequestParam("mobile") String mobile,

			@RequestParam("shop_name") String shopName,

			@RequestParam(value = "banner_image", required = false) MultipartFile bannerImage,

			@RequestParam("about_us") String aboutUs,

			@RequestParam("payment_method") String paymentMethod,

			@RequestParam(value = "upi_id", required = false) String upiId,

			@RequestParam(value = "payment_url", required = false) String paymentUrl,

			@RequestParam(value = "whatsapp_number", required = false) String whatsappNumber,

			@RequestParam(value = "shipping_charges", required = false) BigDecimal shippingCharges,

			@RequestParam(value = "seller_note", required = false) String sellerNote,

			@RequestParam(value = "seller_remark", required = false) String sellerRemark,
			@AuthenticationPrincipal Jwt jwt) {

		try {

			jwtValidationUtil.validateSellerMobile(jwt, mobile);

			ShopDetailsRequest request = createRequest(mobile, shopName, bannerImage, aboutUs, paymentMethod, upiId,
					paymentUrl, whatsappNumber, shippingCharges, sellerNote, sellerRemark);

			return new ApiResponse<>(true, "Shop details updated successfully", shopService.updateShopDetails(request));

		} catch (IllegalArgumentException e) {

			return new ApiResponse<>(false, e.getMessage(), null);

		} catch (IOException e) {

			return new ApiResponse<>(false, "Banner image processing or upload failed", null);

		} catch (Exception e) {

			return new ApiResponse<>(false, "Failed to update shop details", null);
		}
	}

	// =====================================================
	// GET SHOP DETAILS
	// =====================================================

	@GetMapping(value = "/get-shop-details", produces = MediaType.APPLICATION_JSON_VALUE)
	public ApiResponse<ShopDetailsResponse> getShopDetails(

			@RequestParam("mobile") String mobile, @AuthenticationPrincipal Jwt jwt) {

		try {

			jwtValidationUtil.validateSellerMobile(jwt, mobile);

			return new ApiResponse<>(true, "Shop details fetched successfully", shopService.getShopDetails(mobile));

		} catch (IllegalArgumentException e) {

			return new ApiResponse<>(false, e.getMessage(), null);

		} catch (Exception e) {

			return new ApiResponse<>(false, "Failed to fetch shop details", null);
		}
	}

	// =====================================================
	// CREATE REQUEST DTO
	// =====================================================

	private ShopDetailsRequest createRequest(

			String mobile,

			String shopName,

			MultipartFile bannerImage,

			String aboutUs,

			String paymentMethod,

			String upiId,

			String paymentUrl,

			String whatsappNumber,

			BigDecimal shippingCharges,

			String sellerNote,

			String sellerRemark) {

		ShopDetailsRequest request = new ShopDetailsRequest();

		request.setMobile(mobile);

		request.setShopName(shopName);

		request.setBannerImage(bannerImage);

		request.setAboutUs(aboutUs);

		request.setPaymentMethod(paymentMethod);

		request.setUpiId(upiId);

		request.setPaymentUrl(paymentUrl);

		request.setWhatsappNumber(whatsappNumber);

		request.setShippingCharges(shippingCharges);

		request.setSellerNote(sellerNote);

		request.setSellerRemark(sellerRemark);

		return request;
	}
}