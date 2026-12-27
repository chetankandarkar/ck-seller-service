package com.ck.ecommerce.config;

import java.io.IOException;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationConverter;
import org.springframework.security.oauth2.server.resource.authentication.JwtGrantedAuthoritiesConverter;
import org.springframework.security.web.SecurityFilterChain;

import com.ck.ecommerce.dto.ApiResponse;

import jakarta.servlet.http.HttpServletResponse;
import tools.jackson.databind.ObjectMapper;

@Configuration
@EnableWebSecurity
public class SecurityConfig {

    private final ObjectMapper objectMapper;

    public SecurityConfig(ObjectMapper objectMapper) {
        this.objectMapper = objectMapper;
    }

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http)
            throws Exception {

        http
            // REST API does not require CSRF protection
            .csrf(AbstractHttpConfigurer::disable)

            // Disable default login mechanisms
            .formLogin(AbstractHttpConfigurer::disable)
            .httpBasic(AbstractHttpConfigurer::disable)

            // JWT-based stateless authentication
            .sessionManagement(session ->
                session.sessionCreationPolicy(
                        SessionCreationPolicy.STATELESS
                )
            )

            // Endpoint authorization
            .authorizeHttpRequests(auth -> auth

                // Public endpoints
                .requestMatchers(
                        "/seller/login",
                        "/auth/refresh-token",
                        "/auth/logout",
                        "/heartbeat",
                        "/cache/**"
                ).permitAll()

                .requestMatchers(
                        HttpMethod.POST,
                        "/seller/seller-enquiry"
                ).permitAll()

                // ADMIN-only endpoints
                .requestMatchers("/admin/**")
                        .hasRole("ADMIN")

                // SELLER-only endpoints
                .requestMatchers("/seller/**")
                        .hasRole("SELLER")
                .requestMatchers("/category/**")
                        .hasRole("SELLER")

                // All remaining endpoints require authentication
                .anyRequest().authenticated()
            )

            // Authentication and authorization exception handling
            .exceptionHandling(exception -> exception

                // 401 - Missing authentication
                .authenticationEntryPoint(
                    (request, response, ex) ->
                        writeErrorResponse(
                                response,
                                HttpServletResponse.SC_UNAUTHORIZED,
                                "Authentication required"
                        )
                )

                // 403 - Insufficient permission
                .accessDeniedHandler(
                    (request, response, ex) ->
                        writeErrorResponse(
                                response,
                                HttpServletResponse.SC_FORBIDDEN,
                                "Access denied"
                        )
                )
            )

            // JWT authentication
            .oauth2ResourceServer(oauth2 -> oauth2

                // 401 - Invalid, expired or missing JWT
                .authenticationEntryPoint(
                    (request, response, ex) ->
                        writeErrorResponse(
                                response,
                                HttpServletResponse.SC_UNAUTHORIZED,
                                "Invalid, expired or missing access token"
                        )
                )

                // 403 - JWT role does not have permission
                .accessDeniedHandler(
                    (request, response, ex) ->
                        writeErrorResponse(
                                response,
                                HttpServletResponse.SC_FORBIDDEN,
                                "You do not have permission to access this endpoint"
                        )
                )

                .jwt(jwt ->
                    jwt.jwtAuthenticationConverter(
                            jwtAuthenticationConverter()
                    )
                )
            );

        return http.build();
    }

    /**
     * Converts JWT role claim into Spring Security authorities.
     *
     * JWT role = ADMIN  -> ROLE_ADMIN
     * JWT role = SELLER -> ROLE_SELLER
     */
    @Bean
    public JwtAuthenticationConverter jwtAuthenticationConverter() {

        JwtGrantedAuthoritiesConverter authoritiesConverter =
                new JwtGrantedAuthoritiesConverter();

        authoritiesConverter.setAuthoritiesClaimName("role");
        authoritiesConverter.setAuthorityPrefix("ROLE_");

        JwtAuthenticationConverter converter =
                new JwtAuthenticationConverter();

        converter.setJwtGrantedAuthoritiesConverter(
                authoritiesConverter
        );

        return converter;
    }

    /**
     * Writes authentication and authorization errors
     * using the common ApiResponse format.
     */
    private void writeErrorResponse(
            HttpServletResponse response,
            int httpStatus,
            String message) throws IOException {

        ApiResponse<Object> apiResponse = new ApiResponse<>(
                false,
                message,
                null
        );

        response.setStatus(httpStatus);
        response.setContentType(
                MediaType.APPLICATION_JSON_VALUE
        );
        response.setCharacterEncoding("UTF-8");

        objectMapper.writeValue(
                response.getOutputStream(),
                apiResponse
        );
    }
}