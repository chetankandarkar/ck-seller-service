package com.ck.ecommerce.service;

public interface JwtService {

    String generateAccessToken(
            String username,
            String role);

    String generateRefreshToken();

    String hashRefreshToken(
            String refreshToken);

}