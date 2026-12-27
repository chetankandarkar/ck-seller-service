package com.ck.ecommerce.service;

import com.ck.ecommerce.dto.AddAmountRequest;
import com.ck.ecommerce.dto.AdminPaymentDetailsResponse;
import com.ck.ecommerce.dto.AdminPaymentRequest;
import com.ck.ecommerce.dto.ApiResponse;
import com.ck.ecommerce.dto.RejectPaymentRequest;
import com.ck.ecommerce.dto.SellerAmountResponse;
import com.ck.ecommerce.dto.SellerOnboardRequest;
import com.ck.ecommerce.dto.SellerPaymentRejectionResponse;
import com.ck.ecommerce.dto.UpdateSellerStatusRequest;

public interface AdminService {

	ApiResponse<String> sellerOnboard(SellerOnboardRequest request);
    
	ApiResponse<AdminPaymentDetailsResponse> getPaymentDetails(AdminPaymentRequest request);

	ApiResponse<String> approvePayment(AdminPaymentRequest request);

	ApiResponse<String> sendSellerBillMail(String paymentId) throws Exception;

	ApiResponse<String> resetSellerPassword(String string);
	
	ApiResponse<String> updateSellerStatus(UpdateSellerStatusRequest request);

	ApiResponse<SellerAmountResponse> addAmount(AddAmountRequest request);
	
	ApiResponse<SellerPaymentRejectionResponse> rejectPayment(RejectPaymentRequest request);
}