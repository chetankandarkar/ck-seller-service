package com.ck.ecommerce.service.impl;

import java.time.Instant;

import org.springframework.beans.factory.annotation.Value;

import org.springframework.stereotype.Service;

import org.springframework.transaction.annotation.Transactional;

import com.ck.ecommerce.dto.ApiResponse;
import com.ck.ecommerce.dto.TokenResponse;

import com.ck.ecommerce.entity.AuthRefreshToken;

import com.ck.ecommerce.repository.AuthRefreshTokenRepository;

import com.ck.ecommerce.service.JwtService;
import com.ck.ecommerce.service.RefreshTokenService;

@Service
public class RefreshTokenServiceImpl implements RefreshTokenService {

	private final AuthRefreshTokenRepository repository;

	private final JwtService jwtService;

	@Value("${jwt.access-expiry-minutes}")
	private long accessExpiryMinutes;

	@Value("${jwt.refresh-expiry-days}")
	private long refreshExpiryDays;

	public RefreshTokenServiceImpl(AuthRefreshTokenRepository repository, JwtService jwtService) {

		this.repository = repository;

		this.jwtService = jwtService;
	}

	// =========================================
	// CREATE TOKENS AFTER SUCCESSFUL LOGIN
	// =========================================

	@Override
	@Transactional
	public TokenResponse createLoginTokens(String username, String role) {

		return issueTokens(username, role);
	}

	// =========================================
	// REFRESH ACCESS TOKEN
	// =========================================

	@Override
	@Transactional
	public ApiResponse<TokenResponse> refreshToken(String refreshToken) {

		if (refreshToken == null || refreshToken.isBlank()) {

			return new ApiResponse<>(false, "Refresh token is required", null);
		}

		String tokenHash = jwtService.hashRefreshToken(refreshToken);

		AuthRefreshToken existingToken = repository.findByTokenHash(tokenHash).orElse(null);

		if (existingToken == null) {

			return new ApiResponse<>(false, "Invalid refresh token", null);
		}

		Instant now = Instant.now();

		if (existingToken.isRevoked()) {

			return new ApiResponse<>(false, "Refresh token already used or revoked", null);
		}

		if (!existingToken.getExpiresAt().isAfter(now)) {

			return new ApiResponse<>(false, "Refresh token expired. Please login again", null);
		}

		// Atomically consume old refresh token

		int updatedRows = repository.consumeRefreshToken(tokenHash, now);

		if (updatedRows != 1) {

			return new ApiResponse<>(false, "Refresh token is no longer valid", null);
		}

		// Generate and save new tokens

		TokenResponse tokenResponse = issueTokens(existingToken.getUsername(), existingToken.getRole());

		return new ApiResponse<>(true, "Token refreshed successfully", tokenResponse);
	}

	// =========================================
	// LOGOUT
	// =========================================

	@Override
	@Transactional
	public ApiResponse<Void> logout(String refreshToken) {

		if (refreshToken == null || refreshToken.isBlank()) {

			return new ApiResponse<>(false, "Refresh token is required", null);
		}

		String tokenHash = jwtService.hashRefreshToken(refreshToken);

		int updatedRows = repository.consumeRefreshToken(tokenHash, Instant.now());

		if (updatedRows != 1) {

			return new ApiResponse<>(false, "Refresh token is already invalid", null);
		}

		return new ApiResponse<>(true, "Logout successful", null);
	}

	// =========================================
	// COMMON METHOD TO GENERATE TOKENS
	// =========================================

	private TokenResponse issueTokens(String username, String role) {

		Instant now = Instant.now();

		// Generate access JWT

		String accessToken = jwtService.generateAccessToken(username, role);

		// Generate random refresh token

		String refreshToken = jwtService.generateRefreshToken();

		// Hash refresh token before storing in DB

		String tokenHash = jwtService.hashRefreshToken(refreshToken);

		AuthRefreshToken entity = new AuthRefreshToken();

		entity.setUsername(username);

		entity.setRole(role);

		entity.setTokenHash(tokenHash);

		entity.setCreatedAt(now);

		entity.setExpiresAt(now.plusSeconds(refreshExpiryDays * 24 * 60 * 60));

		entity.setRevoked(false);

		repository.save(entity);

		return new TokenResponse(accessToken, refreshToken, "Bearer", accessExpiryMinutes * 60);
	}
}