package com.ck.ecommerce.service;

import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;

import com.ck.ecommerce.config.GoogleScriptUrlCache;
import com.ck.ecommerce.dto.SellerPaymentGoogleScriptRequest;

import lombok.extern.slf4j.Slf4j;

@Service
@Slf4j
public class SellerPaymentNotificationService {

	private final RestClient restClient;

	private final GoogleScriptUrlCache googleScriptUrlCache;

	public SellerPaymentNotificationService(RestClient restClient, GoogleScriptUrlCache googleScriptUrlCache) {

		this.restClient = restClient;
		this.googleScriptUrlCache = googleScriptUrlCache;
	}

	@Async
	public void sendPaymentNotification(SellerPaymentGoogleScriptRequest request) {

		try {

			String paymentUrl = googleScriptUrlCache.getUrl("seller.payment.script.url");

			String response = restClient.post().uri(paymentUrl).header("Content-Type", "application/json")
					.body(request).retrieve().body(String.class);

			log.info("Google Script notification sent successfully. Payment ID: {}", request.getPayment_id());

			log.info("Google Script response: {}", response);

		} catch (Exception e) {

			log.error("Google Script notification failed. Payment ID: {}", request.getPayment_id(), e);
		}
	}
}