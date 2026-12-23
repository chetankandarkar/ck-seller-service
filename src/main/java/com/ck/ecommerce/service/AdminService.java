package com.ck.ecommerce.service;

import com.ck.ecommerce.dto.AdminPaymentDetailsResponse;
import com.ck.ecommerce.dto.AdminPaymentRequest;
import com.ck.ecommerce.dto.ApiResponse;
import com.ck.ecommerce.dto.SellerOnboardRequest;

public interface AdminService {

    ApiResponse sellerOnboard(SellerOnboardRequest request);
    
    AdminPaymentDetailsResponse getPaymentDetails(AdminPaymentRequest request);

    String approvePayment(AdminPaymentRequest request);

	String sendSellerBillMail(String paymentId) throws Exception;

	ApiResponse resetSellerPassword(String string);
}