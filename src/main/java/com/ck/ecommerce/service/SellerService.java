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

	ApiResponse<String> sellerEnquiry(SellerEnquiryRequest request);

	ApiResponse<String> registerSeller(SellerRegistrationRequest request);

	ApiResponse<String> updateSellerImageUrls(SellerImageCallbackRequest request);

	ApiResponse<SellerPaymentDetailsResponse> getSellerPaymentDetails(String mobile);

	ApiResponse<SellerPaymentSubmitResponse> submitSellerPayment(SellerPaymentSubmitRequest request);
	
	ApiResponse<SellerPaymentConfirmationResponse> confirmSellerPayment(SellerPaymentConfirmationRequest request);
	
	ApiResponse<String> checkShopNameAvailability(String shopName);

	ApiResponse<String> resetSellerPassword(SellerPasswordResetRequest request);

}