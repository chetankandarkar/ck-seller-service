package com.ck.ecommerce.util;

import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.stereotype.Component;

@Component
public class JwtValidationUtil {

    public void validateSellerMobile(Jwt jwt, String payloadMobile) {

        // Validate JWT
        if (jwt == null) {
            throw new AccessDeniedException(
                    "Authentication token is missing"
            );
        }

        // Get mobile number from JWT subject
        String tokenMobile = jwt.getSubject();

        // Get role from JWT
        String role = jwt.getClaimAsString("role");

        // Validate seller role
        if (!"SELLER".equals(role)) {
            throw new AccessDeniedException(
                    "Only sellers can access this endpoint"
            );
        }

        // Validate token mobile
        if (tokenMobile == null || tokenMobile.isBlank()) {
            throw new AccessDeniedException(
                    "Mobile number is missing in token"
            );
        }

        // Validate request mobile
        if (payloadMobile == null || payloadMobile.isBlank()) {
            throw new IllegalArgumentException(
                    "Mobile number is required"
            );
        }

        // Compare payload mobile with token mobile
        if (!tokenMobile.equals(payloadMobile.trim())) {
            throw new AccessDeniedException(
                    "Payload mobile number does not match token mobile number"
            );
        }
    }
}