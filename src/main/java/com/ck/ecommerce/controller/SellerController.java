package com.ck.ecommerce.controller;

import org.springframework.http.MediaType;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.ck.ecommerce.dto.ApiResponse;
import com.ck.ecommerce.dto.SellerEnquiryRequest;
import com.ck.ecommerce.dto.SellerImageCallbackRequest;
import com.ck.ecommerce.dto.SellerPasswordResetRequest;
import com.ck.ecommerce.dto.SellerPaymentConfirmationRequest;
import com.ck.ecommerce.dto.SellerPaymentConfirmationResponse;
import com.ck.ecommerce.dto.SellerPaymentDetailsResponse;
import com.ck.ecommerce.dto.SellerPaymentSubmitRequest;
import com.ck.ecommerce.dto.SellerPaymentSubmitResponse;
import com.ck.ecommerce.dto.SellerRegistrationRequest;
import com.ck.ecommerce.service.SellerService;
import com.ck.ecommerce.util.JwtValidationUtil;

@RestController
public class SellerController {

	private final SellerService sellerService;
	private final JwtValidationUtil jwtValidationUtil;

	public SellerController(SellerService sellerService, JwtValidationUtil jwtValidationUtil) {
		this.sellerService = sellerService;
		this.jwtValidationUtil = jwtValidationUtil;
	}

	@PostMapping("/seller-enquiry")
	public ApiResponse<String> sellerEnquiry(@RequestBody SellerEnquiryRequest request) {

		ApiResponse<String> response = sellerService.sellerEnquiry(request);

		return response;
	}

	@PostMapping(value = "/seller-registration", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
	public ApiResponse<String> registerSeller(@ModelAttribute SellerRegistrationRequest request) {

		return sellerService.registerSeller(request);
	}

	@PostMapping("/seller-registration/images-callback")
	public ApiResponse<String> updateSellerImageUrls(@RequestBody SellerImageCallbackRequest request) {

		return sellerService.updateSellerImageUrls(request);
	}

	@GetMapping("/payment-details/{mobile}")
	public ApiResponse<SellerPaymentDetailsResponse> getSellerPaymentDetails(@PathVariable String mobile, @AuthenticationPrincipal Jwt jwt) {

		jwtValidationUtil.validateSellerMobile(jwt, mobile);

		return sellerService.getSellerPaymentDetails(mobile);
	}

	@PostMapping("/payment-submit")
	public ApiResponse<SellerPaymentSubmitResponse> submitSellerPayment(
			@RequestBody SellerPaymentSubmitRequest request) {

		return sellerService.submitSellerPayment(request);
	}

	@PostMapping("/payment-confirmation")
	public ApiResponse<SellerPaymentConfirmationResponse> confirmSellerPayment(@RequestBody SellerPaymentConfirmationRequest request) {

		return sellerService.confirmSellerPayment(request);
	}

	@GetMapping("/check-shopname-availability")
	public ApiResponse<String> checkShopNameAvailability(@RequestParam String shopName) {

		return sellerService.checkShopNameAvailability(shopName);
	}

	@PostMapping("/seller-password-reset")
	public ApiResponse<String> resetSellerPassword(@RequestBody SellerPasswordResetRequest request) {

		return sellerService.resetSellerPassword(request);
	}
}