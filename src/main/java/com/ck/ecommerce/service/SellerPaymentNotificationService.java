package com.ck.ecommerce.service;

import com.ck.ecommerce.dto.SellerPaymentGoogleScriptRequest;

import lombok.extern.slf4j.Slf4j;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;

@Service
@Slf4j
public class SellerPaymentNotificationService {

    private final RestClient restClient;

    @Value("${seller.payment.google-script-url}")
    private String googleScriptUrl;

    public SellerPaymentNotificationService() {
        this.restClient = RestClient.create();
    }

    @Async
    public void sendPaymentNotification(
            SellerPaymentGoogleScriptRequest request) {

        try {

            String response = restClient.post()
                    .uri(googleScriptUrl)
                    .header("Content-Type", "application/json")
                    .body(request)
                    .retrieve()
                    .body(String.class);

            log.info(
                    "Google Script notification sent successfully. Payment ID: {}",
                    request.getPayment_id()
            );

            log.info("Google Script response: {}", response);

        } catch (Exception e) {

            log.error(
                    "Google Script notification failed. Payment ID: {}",
                    request.getPayment_id(),
                    e
            );
        }
    }
}