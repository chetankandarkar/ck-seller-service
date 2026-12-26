package com.ck.ecommerce.service;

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

public interface SellerService {

	ApiResponse<?> sellerEnquiry(SellerEnquiryRequest request);

	ApiResponse<?> registerSeller(SellerRegistrationRequest request);

	ApiResponse<?> updateSellerImageUrls(SellerImageCallbackRequest request);

	SellerPaymentDetailsResponse getSellerPaymentDetails(String mobile);

	SellerPaymentSubmitResponse submitSellerPayment(SellerPaymentSubmitRequest request);
	
	SellerPaymentConfirmationResponse confirmSellerPayment(SellerPaymentConfirmationRequest request);
	
	ApiResponse<?> checkShopNameAvailability(String shopName);

	ApiResponse<?> resetSellerPassword(SellerPasswordResetRequest request);

}