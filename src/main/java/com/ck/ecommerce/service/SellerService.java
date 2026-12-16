package com.ck.ecommerce.service;

import com.ck.ecommerce.dto.ApiResponse;
import com.ck.ecommerce.dto.SellerEnquiryRequest;
import com.ck.ecommerce.dto.SellerImageCallbackRequest;
import com.ck.ecommerce.dto.SellerPaymentDetailsResponse;
import com.ck.ecommerce.dto.SellerRegistrationRequest;

public interface SellerService {

	ApiResponse sellerEnquiry(SellerEnquiryRequest request);

	ApiResponse registerSeller(SellerRegistrationRequest request);

	ApiResponse updateSellerImageUrls(SellerImageCallbackRequest request);
	
	SellerPaymentDetailsResponse getSellerPaymentDetails(String mobile);

}