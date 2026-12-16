package com.ck.ecommerce.event;

public record SellerEnquiryEvent(
        String name,
        String mobile,
        String email,
        String location,
        String description
) {
}