package com.ck.ecommerce.dto;

import java.math.BigDecimal;

import org.springframework.web.multipart.MultipartFile;

import lombok.Data;

@Data
public class ShopDetailsRequest {

    private String mobile;

    private String shopName;

    private MultipartFile bannerImage;

    private String aboutUs;

    private String paymentMethod;

    private String upiId;

    private String paymentUrl;

    private String whatsappNumber;

    private BigDecimal shippingCharges;

    private String sellerNote;

    private String sellerRemark;
}