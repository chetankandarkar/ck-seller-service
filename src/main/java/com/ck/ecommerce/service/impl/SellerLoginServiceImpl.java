package com.ck.ecommerce.service.impl;

import com.ck.ecommerce.dto.SellerLoginRequest;
import com.ck.ecommerce.dto.SellerLoginResponse;
import com.ck.ecommerce.entity.SellerMaster;
import com.ck.ecommerce.enums.SellerLoginStatus;
import com.ck.ecommerce.repository.SellerEnquiryRepository;
import com.ck.ecommerce.repository.SellerMasterRepository;
import com.ck.ecommerce.service.SellerLoginService;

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

    public SellerLoginServiceImpl(
            SellerMasterRepository sellerMasterRepository,
            SellerEnquiryRepository sellerEnquiryRepository,
            PasswordEncoder passwordEncoder,
            MessageSource messageSource) {

        this.sellerMasterRepository = sellerMasterRepository;
        this.sellerEnquiryRepository = sellerEnquiryRepository;
        this.passwordEncoder = passwordEncoder;
        this.messageSource = messageSource;
    }

    @Override
    public SellerLoginResponse sellerLogin(SellerLoginRequest request) {

        // Validate mobile number
        if (request == null || request.mobile() == null
                || request.mobile().isBlank()) {
            return buildResponse(SellerLoginStatus.INVALID);
        }

        String mobile = request.mobile().trim();

        // Check seller_master first
        var sellerOptional = sellerMasterRepository.findById(mobile);

        if (sellerOptional.isPresent()) {

            SellerMaster seller = sellerOptional.get();

            // Verify password
            if (!isPasswordValid(request.password(), seller.getPasswordHash())) {
                return buildResponse(SellerLoginStatus.PASSWORD_INCORRECT);
            }

            // Return response based on seller status
            SellerLoginStatus loginStatus =
                    SellerLoginStatus.fromSellerStatus(seller.getSellerStatus());

            return buildResponse(loginStatus);
        }

        // Seller not found in seller_master.
        // Check seller_enquiry.
        boolean enquiryExists = sellerEnquiryRepository.existsById(mobile);

        if (enquiryExists) {
            return buildResponse(SellerLoginStatus.SELLER_WITH_ENQUIERY);
        }

        return buildResponse(SellerLoginStatus.SELLER_WITHOUT_ENQUIERY);
    }

    private boolean isPasswordValid(String encodedPassword, String passwordHash) {

        if (encodedPassword == null || encodedPassword.isBlank()
                || passwordHash == null || passwordHash.isBlank()) {
            return false;
        }

        try {
            byte[] decodedBytes = Base64.getDecoder().decode(encodedPassword);

            String rawPassword = new String(
                    decodedBytes,
                    StandardCharsets.UTF_8
            );

            return passwordEncoder.matches(rawPassword, passwordHash);

        } catch (IllegalArgumentException exception) {
            // Invalid Base64 input
            return false;
        }
    }

    private SellerLoginResponse buildResponse(SellerLoginStatus status) {

        String message = messageSource.getMessage(
                status.getMessageKey(),
                null,
                Locale.getDefault()
        );

        return new SellerLoginResponse(
                status.getResponseCode(),
                status.getSellerStatus(),
                message
        );
    }
}
