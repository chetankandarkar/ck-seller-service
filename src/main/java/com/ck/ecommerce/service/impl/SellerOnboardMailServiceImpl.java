
package com.ck.ecommerce.service.impl;

import java.nio.charset.StandardCharsets;
import java.util.Base64;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;

import com.ck.ecommerce.config.GoogleScriptUrlCache;
import com.ck.ecommerce.event.SellerOnboardEvent;
import com.ck.ecommerce.service.SellerOnboardMailService;

@Service
public class SellerOnboardMailServiceImpl implements SellerOnboardMailService {

    private static final Logger log =
            LoggerFactory.getLogger(SellerOnboardMailServiceImpl.class);

    private final RestClient restClient;

    private final GoogleScriptUrlCache googleScriptUrlCache;

    public SellerOnboardMailServiceImpl(
            RestClient restClient,
            GoogleScriptUrlCache googleScriptUrlCache) {

        this.restClient = restClient;
        this.googleScriptUrlCache = googleScriptUrlCache;
    }

    @Override
    public void sendLoginDetails(SellerOnboardEvent event) {

        try {
            log.info("Sending seller login details for mobile: {}",
                    event.mobile());

            // Encode temporary password using Base64
            String encodedPassword = Base64.getEncoder().encodeToString(
                    event.temporaryPassword().getBytes(StandardCharsets.UTF_8)
            );

            LoginMailRequest request = new LoginMailRequest(
                    "LOGIN_DETAILS_MAIL",
                    event.name(),
                    event.mobile(),
                    event.email(),
                    encodedPassword,
                    event.totalProducts(),
                    event.registrationAmount(),
                    event.monthlyPayableAmount(),
                    event.totalPayableAmount(),
                    event.ecommerceUrl()
            );
            
            String loginUrl = googleScriptUrlCache.getUrl("seller.login.mail.url");


            String response = restClient.post()
                    .uri(loginUrl)
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(request)
                    .retrieve()
                    .body(String.class);

            log.info("Google Apps Script response: {}", response);

        } catch (Exception e) {

            log.error(
                    "Failed to send seller login details for mobile: {}",
                    event.mobile(),
                    e
            );
        }
    }

    private record LoginMailRequest(
            String mailType,
            String name,
            String mobile,
            String email,
            String password,
            Integer totalProducts,
            java.math.BigDecimal registrationAmount,
            java.math.BigDecimal monthlyPayableAmount,
            java.math.BigDecimal totalPayableAmount,
            String ecommerceUrl
    ) {}
}