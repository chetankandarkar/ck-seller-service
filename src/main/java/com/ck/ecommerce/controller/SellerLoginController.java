
package com.ck.ecommerce.controller;

import com.ck.ecommerce.dto.SellerLoginRequest;
import com.ck.ecommerce.dto.SellerLoginResponse;
import com.ck.ecommerce.service.SellerLoginService;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/seller")
public class SellerLoginController {

    private final SellerLoginService sellerLoginService;

    public SellerLoginController(SellerLoginService sellerLoginService) {
        this.sellerLoginService = sellerLoginService;
    }

    @PostMapping("/login")
    public ResponseEntity<SellerLoginResponse> sellerLogin(
            @RequestBody SellerLoginRequest request) {

        return ResponseEntity.ok(
                sellerLoginService.sellerLogin(request)
        );
    }
}
