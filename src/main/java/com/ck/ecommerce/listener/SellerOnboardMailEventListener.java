package com.ck.ecommerce.listener;

import com.ck.ecommerce.event.SellerOnboardEvent;
import com.ck.ecommerce.service.SellerOnboardMailService;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionalEventListener;
import org.springframework.transaction.event.TransactionPhase;

@Component
public class SellerOnboardMailEventListener {

    private static final Logger log =
            LoggerFactory.getLogger(SellerOnboardMailEventListener.class);

    private final SellerOnboardMailService mailService;

    public SellerOnboardMailEventListener(
            SellerOnboardMailService mailService) {
        this.mailService = mailService;
    }

    @Async("sellerMailExecutor")
    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void handleSellerOnboard(SellerOnboardEvent event) {

        log.info("Seller onboarding committed. Starting login email.");

        mailService.sendLoginDetails(event);
    }
}