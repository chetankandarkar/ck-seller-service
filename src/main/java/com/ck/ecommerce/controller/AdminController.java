
package com.ck.ecommerce.controller;

import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.ck.ecommerce.dto.AddAmountRequest;
import com.ck.ecommerce.dto.AdminPaymentDetailsResponse;
import com.ck.ecommerce.dto.AdminPaymentRequest;
import com.ck.ecommerce.dto.ApiResponse;
import com.ck.ecommerce.dto.RejectPaymentRequest;
import com.ck.ecommerce.dto.SellerOnboardRequest;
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
	public ResponseEntity<ApiResponse<?>> sellerOnboard(@RequestBody SellerOnboardRequest request) {

		ApiResponse<?> response = adminService.sellerOnboard(request);

		if (response.isStatus()) {
			return ResponseEntity.status(HttpStatus.CREATED).body(response);
		}

		return ResponseEntity.badRequest().body(response);
	}

	@PostMapping("/payment-details")
	public ResponseEntity<AdminPaymentDetailsResponse> getPaymentDetails(@RequestBody AdminPaymentRequest request) {

		AdminPaymentDetailsResponse response = adminService.getPaymentDetails(request);

		return ResponseEntity.ok(response);
	}

	@PostMapping("/payment-approve")
	public ResponseEntity<String> approvePayment(@RequestBody AdminPaymentRequest request) {

		String response = adminService.approvePayment(request);

		return ResponseEntity.ok(response);
	}

	@PostMapping("/sendSellerBillMail")
	public ResponseEntity<?> sendSellerBillMail(@RequestBody SendSellerBillMailRequest request) {

		try {
			String response = adminService.sendSellerBillMail(request.getPaymentId());

			return ResponseEntity.ok().contentType(MediaType.APPLICATION_JSON).body(response);

		} catch (Exception e) {
			return ResponseEntity.internalServerError().body(Map.of("status", false, "message",
					"Failed to send seller bill", "error", e.getMessage() != null ? e.getMessage() : "Unknown error"));
		}
	}

	@PostMapping("/resetSellerPassword")
	public ResponseEntity<ApiResponse<?>> resetSellerPassword(@RequestBody Map<String, String> request) {

		ApiResponse<?> response = adminService.resetSellerPassword(request.get("mobile"));

		return ResponseEntity.ok(response);
	}

	@PostMapping("/update-seller-status")
	public ResponseEntity<ApiResponse<?>> updateSellerStatus(@RequestBody UpdateSellerStatusRequest request) {

		return ResponseEntity.ok(adminService.updateSellerStatus(request));
	}

	@PostMapping("/add-amount")
	public ResponseEntity<ApiResponse<?>> addAmount(@RequestBody AddAmountRequest request) {

		return ResponseEntity.ok(adminService.addAmount(request));
	}
	
	@PostMapping("/reject-payment")
	public ResponseEntity<ApiResponse<?>> rejectPayment(
	        @RequestBody RejectPaymentRequest request) {

	    ApiResponse<?> response = adminService.rejectPayment(request);

	    if (response.isStatus()) {
	        return ResponseEntity.ok(response);
	    }

	    return ResponseEntity.badRequest().body(response);
	}
}
