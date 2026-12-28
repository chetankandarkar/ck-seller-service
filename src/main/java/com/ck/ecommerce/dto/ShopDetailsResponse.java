package com.ck.ecommerce.dto;

import java.math.BigDecimal;

import com.ck.ecommerce.enums.PaymentMethod;

public record ShopDetailsResponse(

        String mobile,

        String shopName,

        String bannerImage,

        String aboutUs,

        PaymentMethod paymentMethod,

        String upiId,

        String paymentUrl,

        String whatsappNumber,

        BigDecimal shippingCharges,

        String sellerNote,

        String sellerRemark

) {}