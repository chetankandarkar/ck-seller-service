package com.ck.ecommerce.service.impl;

import java.nio.charset.StandardCharsets;

import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;

import java.time.Instant;

import java.util.Base64;
import java.util.HexFormat;

import org.springframework.beans.factory.annotation.Value;

import org.springframework.security.oauth2.jwt.JwsHeader;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;

import org.springframework.stereotype.Service;

import com.ck.ecommerce.service.JwtService;

@Service
public class JwtServiceImpl implements JwtService {

    private final JwtEncoder jwtEncoder;

    private final SecureRandom secureRandom =
            new SecureRandom();

    @Value("${jwt.issuer}")
    private String issuer;

    @Value("${jwt.access-expiry-minutes}")
    private long accessExpiryMinutes;

    public JwtServiceImpl(JwtEncoder jwtEncoder) {

        this.jwtEncoder = jwtEncoder;
    }

    @Override
    public String generateAccessToken(
            String username,
            String role) {

        Instant now = Instant.now();

        JwtClaimsSet claims = JwtClaimsSet.builder()

                .issuer(issuer)

                .subject(username)

                .issuedAt(now)

                .expiresAt(
                    now.plusSeconds(
                        accessExpiryMinutes * 60
                    )
                )

                .claim("role", role)

                .build();

        JwsHeader header = JwsHeader
                .with(MacAlgorithm.HS256)
                .build();

        return jwtEncoder.encode(
                JwtEncoderParameters.from(
                    header,
                    claims
                )
        ).getTokenValue();
    }

    @Override
    public String generateRefreshToken() {

        byte[] randomBytes = new byte[32];

        secureRandom.nextBytes(randomBytes);

        return Base64.getUrlEncoder()

                .withoutPadding()

                .encodeToString(randomBytes);
    }

    @Override
    public String hashRefreshToken(
            String refreshToken) {

        try {

            MessageDigest digest =
                    MessageDigest.getInstance("SHA-256");

            byte[] hash = digest.digest(
                    refreshToken.getBytes(
                        StandardCharsets.UTF_8
                    )
            );

            return HexFormat.of().formatHex(hash);

        } catch (NoSuchAlgorithmException e) {

            throw new IllegalStateException(
                    "SHA-256 not available",
                    e
            );
        }
    }
}