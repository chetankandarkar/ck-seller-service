package com.ck.ecommerce.controller;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.ck.ecommerce.dto.ApiResponse;
import com.ck.ecommerce.dto.RefreshTokenRequest;
import com.ck.ecommerce.dto.TokenResponse;
import com.ck.ecommerce.service.RefreshTokenService;

@RestController
@RequestMapping("/auth")
public class AuthController {

    private final RefreshTokenService refreshTokenService;

    public AuthController(RefreshTokenService refreshTokenService) {
        this.refreshTokenService = refreshTokenService;
    }

    // =========================================
    // REFRESH TOKEN
    // =========================================

    @PostMapping("/refresh-token")
    public ResponseEntity<ApiResponse<TokenResponse>> refreshToken(
            @RequestBody(required = false) RefreshTokenRequest request) {

        if (request == null
                || request.getRefreshToken() == null
                || request.getRefreshToken().isBlank()) {

            return ResponseEntity.badRequest().body(
                    new ApiResponse<>(
                            false,
                            "Valid refresh token is required",
                            null
                    )
            );
        }

        ApiResponse<TokenResponse> response =
                refreshTokenService.refreshToken(request.getRefreshToken());

        return ResponseEntity.status(
                response.isStatus()
                        ? HttpStatus.OK
                        : HttpStatus.UNAUTHORIZED
        ).body(response);
    }

    // =========================================
    // LOGOUT
    // =========================================

    @PostMapping("/logout")
    public ResponseEntity<ApiResponse<Void>> logout(
            @RequestBody(required = false) RefreshTokenRequest request) {

        if (request == null
                || request.getRefreshToken() == null
                || request.getRefreshToken().isBlank()) {

            return ResponseEntity.badRequest().body(
                    new ApiResponse<>(
                            false,
                            "Valid refresh token is required",
                            null
                    )
            );
        }

        ApiResponse<Void> response =
                refreshTokenService.logout(request.getRefreshToken());

        return ResponseEntity.status(
                response.isStatus()
                        ? HttpStatus.OK
                        : HttpStatus.UNAUTHORIZED
        ).body(response);
    }
}