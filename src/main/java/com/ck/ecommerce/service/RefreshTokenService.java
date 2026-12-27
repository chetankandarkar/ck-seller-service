package com.ck.ecommerce.service;

import com.ck.ecommerce.dto.ApiResponse;
import com.ck.ecommerce.dto.TokenResponse;

public interface RefreshTokenService {

    TokenResponse createLoginTokens(String username, String role);

    ApiResponse<TokenResponse> refreshToken(String refreshToken);

    ApiResponse<Void> logout(String refreshToken);
}