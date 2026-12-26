package com.ck.ecommerce.service;

import com.ck.ecommerce.dto.AddAmountRequest;
import com.ck.ecommerce.dto.AdminPaymentDetailsResponse;
import com.ck.ecommerce.dto.AdminPaymentRequest;
import com.ck.ecommerce.dto.ApiResponse;
import com.ck.ecommerce.dto.RejectPaymentRequest;
import com.ck.ecommerce.dto.SellerOnboardRequest;
import com.ck.ecommerce.dto.UpdateSellerStatusRequest;

public interface AdminService {

	ApiResponse<?> sellerOnboard(SellerOnboardRequest request);
    
    AdminPaymentDetailsResponse getPaymentDetails(AdminPaymentRequest request);

    String approvePayment(AdminPaymentRequest request);

	String sendSellerBillMail(String paymentId) throws Exception;

	ApiResponse<?> resetSellerPassword(String string);
	
	ApiResponse<?> updateSellerStatus(UpdateSellerStatusRequest request);

	ApiResponse<?> addAmount(AddAmountRequest request);
	
	ApiResponse<?> rejectPayment(RejectPaymentRequest request);
}