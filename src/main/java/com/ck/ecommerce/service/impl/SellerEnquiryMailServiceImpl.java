package com.ck.ecommerce.service.impl;

import com.ck.ecommerce.config.GoogleScriptUrlCache;
import com.ck.ecommerce.event.SellerEnquiryEvent;
import com.ck.ecommerce.service.SellerEnquiryMailService;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;

@Service
public class SellerEnquiryMailServiceImpl implements SellerEnquiryMailService {

    private static final Logger log =
            LoggerFactory.getLogger(SellerEnquiryMailServiceImpl.class);

    private final RestClient restClient;
    
    private final GoogleScriptUrlCache googleScriptUrlCache;

    public SellerEnquiryMailServiceImpl(
            RestClient restClient,
            GoogleScriptUrlCache googleScriptUrlCache) {

        this.restClient = restClient;
        this.googleScriptUrlCache = googleScriptUrlCache;
    }

    @Override
    public void sendEnquiryMail(SellerEnquiryEvent event) {

        try {

            log.info("Sending seller enquiry mail request for mobile: {}",
                    event.mobile());
            
            String url = googleScriptUrlCache.getUrl("seller.enquiry.mail.url");

            String response = restClient.post()
                    .uri(url)
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(event)
                    .retrieve()
                    .body(String.class);

            log.info("Seller enquiry mail API response: {}", response);

        } catch (Exception e) {

            log.error("Failed to send seller enquiry mail for mobile: {}",
                    event.mobile(), e);
        }
    }
}