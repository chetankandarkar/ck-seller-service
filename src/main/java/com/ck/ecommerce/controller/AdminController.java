
package com.ck.ecommerce.controller;

import java.util.Map;

import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.ck.ecommerce.dto.AddAmountRequest;
import com.ck.ecommerce.dto.AdminPaymentDetailsResponse;
import com.ck.ecommerce.dto.AdminPaymentRequest;
import com.ck.ecommerce.dto.ApiResponse;
import com.ck.ecommerce.dto.RejectPaymentRequest;
import com.ck.ecommerce.dto.SellerAmountResponse;
import com.ck.ecommerce.dto.SellerOnboardRequest;
import com.ck.ecommerce.dto.SellerPaymentRejectionResponse;
import com.ck.ecommerce.dto.SendSellerBillMailRequest;
import com.ck.ecommerce.dto.UpdateSellerStatusRequest;
import com.ck.ecommerce.service.AdminService;

@RestController
@RequestMapping("/admin")
public class AdminController {

	private final AdminService adminService;

	public AdminController(AdminService adminService) {
		this.adminService = adminService;
	}

	@PostMapping("/seller-onboard")
	public ApiResponse<String> sellerOnboard(@RequestBody SellerOnboardRequest request) {

		ApiResponse<String> response = adminService.sellerOnboard(request);

		return response;
	}

	@PostMapping("/payment-details")
	public ApiResponse<AdminPaymentDetailsResponse> getPaymentDetails(@RequestBody AdminPaymentRequest request) {

		return adminService.getPaymentDetails(request);

	}

	@PostMapping("/payment-approve")
	public ApiResponse<String> approvePayment(@RequestBody AdminPaymentRequest request) {

		return adminService.approvePayment(request);
	}

	@PostMapping("/sendSellerBillMail")
	public ApiResponse<String> sendSellerBillMail(@RequestBody SendSellerBillMailRequest request) {

			try {
				return adminService.sendSellerBillMail(request.getPaymentId());
			} catch (Exception e) {
				return new ApiResponse<>(false, "Bill mailling process", e.toString());
			}
	}

	@PostMapping("/resetSellerPassword")
	public ApiResponse<String> resetSellerPassword(@RequestBody Map<String, String> request) {

		ApiResponse<String> response = adminService.resetSellerPassword(request.get("mobile"));

		return response;
	}

	@PostMapping("/update-seller-status")
	public ApiResponse<String> updateSellerStatus(@RequestBody UpdateSellerStatusRequest request) {

		return adminService.updateSellerStatus(request);
	}

	@PostMapping("/add-amount")
	public ApiResponse<SellerAmountResponse> addAmount(@RequestBody AddAmountRequest request) {

		return adminService.addAmount(request);
	}
	
	@PostMapping("/reject-payment")
	public ApiResponse<SellerPaymentRejectionResponse> rejectPayment(
	        @RequestBody RejectPaymentRequest request) {

	    ApiResponse<SellerPaymentRejectionResponse> response = adminService.rejectPayment(request);
	    return response;
	}
}
