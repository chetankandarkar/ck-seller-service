package com.ck.ecommerce.service.impl;

import com.ck.ecommerce.dto.SellerLoginRequest;
import com.ck.ecommerce.dto.SellerLoginResponse;
import com.ck.ecommerce.dto.TokenResponse;
import com.ck.ecommerce.entity.SellerMaster;
import com.ck.ecommerce.enums.SellerLoginStatus;
import com.ck.ecommerce.repository.SellerEnquiryRepository;
import com.ck.ecommerce.repository.SellerMasterRepository;
import com.ck.ecommerce.service.SellerLoginService;
import com.ck.ecommerce.service.RefreshTokenService;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.MessageSource;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.nio.charset.StandardCharsets;
import java.util.Base64;
import java.util.Locale;

@Service
public class SellerLoginServiceImpl implements SellerLoginService {

	private final SellerMasterRepository sellerMasterRepository;
	private final SellerEnquiryRepository sellerEnquiryRepository;
	private final PasswordEncoder passwordEncoder;
	private final MessageSource messageSource;
	private final RefreshTokenService refreshTokenService;

	@Value("${admin.login.id1}")
	private String adminLoginId1;

	@Value("${admin.login.password1}")
	private String adminPassword1;

	@Value("${admin.login.id2}")
	private String adminLoginId2;

	@Value("${admin.login.password2}")
	private String adminPassword2;

	public SellerLoginServiceImpl(SellerMasterRepository sellerMasterRepository,
			SellerEnquiryRepository sellerEnquiryRepository, PasswordEncoder passwordEncoder,
			MessageSource messageSource, RefreshTokenService refreshTokenService) {

		this.sellerMasterRepository = sellerMasterRepository;
		this.sellerEnquiryRepository = sellerEnquiryRepository;
		this.passwordEncoder = passwordEncoder;
		this.messageSource = messageSource;
		this.refreshTokenService = refreshTokenService;
	}

	@Override
	public SellerLoginResponse sellerLogin(SellerLoginRequest request) {

		// 1. Validate login ID
		if (request == null || request.mobile() == null || request.mobile().isBlank()) {

			return buildResponse(SellerLoginStatus.INVALID);
		}

		String loginId = request.mobile().trim();

		// 2. Check ADMIN login first
		if (isAdminLoginId(loginId)) {

			String adminPasswordHash = getAdminPasswordHash(loginId);

			if (!isPasswordValid(request.password(), adminPasswordHash)) {

				return buildResponse(SellerLoginStatus.PASSWORD_INCORRECT);
			}

			// Generate ADMIN access and refresh tokens
			TokenResponse tokenResponse = refreshTokenService.createLoginTokens(loginId, "ADMIN");

			return buildLoginSuccessResponse(SellerLoginStatus.ACTIVE, "ADMIN", tokenResponse);
		}

		// 3. Existing SELLER login
		var sellerOptional = sellerMasterRepository.findById(loginId);

		if (sellerOptional.isPresent()) {

			SellerMaster seller = sellerOptional.get();

			// Verify seller password
			if (!isPasswordValid(request.password(), seller.getPasswordHash())) {

				return buildResponse(SellerLoginStatus.PASSWORD_INCORRECT);
			}

			SellerLoginStatus loginStatus = SellerLoginStatus.fromSellerStatus(seller.getSellerStatus());

			// Generate token only for ACTIVE seller

			TokenResponse tokenResponse = refreshTokenService.createLoginTokens(loginId, "SELLER");

			return buildLoginSuccessResponse(loginStatus, "SELLER", tokenResponse);

		}

		// 4. Check seller enquiry
		boolean enquiryExists = sellerEnquiryRepository.existsById(loginId);

		if (enquiryExists) {
			return buildResponse(SellerLoginStatus.SELLER_WITH_ENQUIERY);
		}

		return buildResponse(SellerLoginStatus.SELLER_WITHOUT_ENQUIERY);
	}

	// Check whether login ID belongs to ADMIN
	private boolean isAdminLoginId(String loginId) {

		return loginId.equals(adminLoginId1) || loginId.equals(adminLoginId2);
	}

	// Get corresponding ADMIN BCrypt password
	private String getAdminPasswordHash(String loginId) {

		if (loginId.equals(adminLoginId1)) {
			return adminPassword1;
		}

		if (loginId.equals(adminLoginId2)) {
			return adminPassword2;
		}

		return null;
	}

	// Validate Base64 password against BCrypt hash
	private boolean isPasswordValid(String encodedPassword, String passwordHash) {

		if (encodedPassword == null || encodedPassword.isBlank() || passwordHash == null || passwordHash.isBlank()) {

			return false;
		}

		try {
			byte[] decodedBytes = Base64.getDecoder().decode(encodedPassword);

			String rawPassword = new String(decodedBytes, StandardCharsets.UTF_8);

			return passwordEncoder.matches(rawPassword, passwordHash);

		} catch (IllegalArgumentException exception) {
			return false;
		}
	}

	// Existing status response without token
	private SellerLoginResponse buildResponse(SellerLoginStatus status) {

		String message = messageSource.getMessage(status.getMessageKey(), null, Locale.getDefault());

		return new SellerLoginResponse(status.getResponseCode(), status.getSellerStatus(), message, null, null);
	}

	// Successful ADMIN or SELLER login
	private SellerLoginResponse buildLoginSuccessResponse(SellerLoginStatus status, String role,
			TokenResponse tokenResponse) {

		String message = messageSource.getMessage(status.getMessageKey(), null, Locale.getDefault());

		return new SellerLoginResponse(status.getResponseCode(), status.getSellerStatus(), message, role,
				tokenResponse);
	}
}