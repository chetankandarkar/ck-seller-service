package com.ck.ecommerce.component;

import com.ck.ecommerce.event.SellerEnquiryEvent;
import com.ck.ecommerce.service.SellerEnquiryMailService;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionalEventListener;
import org.springframework.transaction.event.TransactionPhase;

@Component
public class SellerEnquiryMailEventListener {

    private static final Logger log =
            LoggerFactory.getLogger(SellerEnquiryMailEventListener.class);

    private final SellerEnquiryMailService sellerEnquiryMailService;

    public SellerEnquiryMailEventListener(
            SellerEnquiryMailService sellerEnquiryMailService) {

        this.sellerEnquiryMailService = sellerEnquiryMailService;
    }

    @Async
    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void handleSellerEnquiry(SellerEnquiryEvent event) {

        log.info("Processing seller enquiry mail asynchronously: {}",
                event.mobile());

        sellerEnquiryMailService.sendEnquiryMail(event);
    }
}