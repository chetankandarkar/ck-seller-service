package com.ck.ecommerce.repository;

import java.time.Instant;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.ck.ecommerce.entity.AuthRefreshToken;

public interface AuthRefreshTokenRepository
        extends JpaRepository<AuthRefreshToken, Long> {

    Optional<AuthRefreshToken> findByTokenHash(
            String tokenHash);

    @Modifying
    @Query("""
        UPDATE AuthRefreshToken t
        SET t.revoked = true,
            t.revokedAt = :now
        WHERE t.tokenHash = :tokenHash
          AND t.revoked = false
          AND t.expiresAt > :now
        """)
    int consumeRefreshToken(
            @Param("tokenHash") String tokenHash,
            @Param("now") Instant now);

    @Modifying
    @Query("""
        UPDATE AuthRefreshToken t
        SET t.revoked = true,
            t.revokedAt = :now
        WHERE t.username = :username
          AND t.role = :role
          AND t.revoked = false
        """)
    int revokeAllTokens(
            @Param("username") String username,
            @Param("role") String role,
            @Param("now") Instant now);
}