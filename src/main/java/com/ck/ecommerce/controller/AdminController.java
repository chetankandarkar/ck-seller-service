package com.ck.ecommerce.controller;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.ck.ecommerce.dto.AdminPaymentDetailsResponse;
import com.ck.ecommerce.dto.AdminPaymentRequest;
import com.ck.ecommerce.dto.ApiResponse;
import com.ck.ecommerce.dto.SellerOnboardRequest;
import com.ck.ecommerce.service.AdminService;

@RestController
@RequestMapping("/admin")
public class AdminController {

    private final AdminService adminService;

    public AdminController(AdminService adminService) {
        this.adminService = adminService;
    }

    @PostMapping("/seller-onboard")
    public ResponseEntity<ApiResponse> sellerOnboard(
            @RequestBody SellerOnboardRequest request) {

        ApiResponse response = adminService.sellerOnboard(request);

        if (response.isStatus()) {
            return ResponseEntity.status(HttpStatus.CREATED).body(response);
        }

        return ResponseEntity.badRequest().body(response);
    }
    
    @PostMapping("/payment-details")
    public ResponseEntity<AdminPaymentDetailsResponse> getPaymentDetails(
            @RequestBody AdminPaymentRequest request) {

        AdminPaymentDetailsResponse response =
                adminService.getPaymentDetails(request);

        return ResponseEntity.ok(response);
    }


    @PostMapping("/payment-approve")
    public ResponseEntity<String> approvePayment(
            @RequestBody AdminPaymentRequest request) {

        String response = adminService.approvePayment(request);

        return ResponseEntity.ok(response);
    }
}