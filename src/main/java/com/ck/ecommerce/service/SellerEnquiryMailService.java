package com.ck.ecommerce.service;

import com.ck.ecommerce.event.SellerEnquiryEvent;

public interface SellerEnquiryMailService {

    void sendEnquiryMail(SellerEnquiryEvent event);

}