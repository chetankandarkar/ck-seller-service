package com.ck.ecommerce.controller;

import com.ck.ecommerce.dto.ApiResponse;
import com.ck.ecommerce.dto.SellerOnboardRequest;
import com.ck.ecommerce.service.AdminService;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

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
}