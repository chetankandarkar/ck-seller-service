package com.ck.ecommerce.entity;

import java.math.BigDecimal;

import com.ck.ecommerce.enums.PaymentMethod;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import lombok.Data;

@Data
@Entity
@Table(name = "shop_master")
public class ShopMaster {

    @Id
    @Column(name = "seller_mobile", length = 10)
    private String sellerMobile;

    @Column(name = "shop_name", length = 150)
    private String shopName;

    @Column(
        name = "banner_image",
        columnDefinition = "TEXT"
    )
    private String bannerImage;

    @Column(
        name = "about_us",
        columnDefinition = "TEXT"
    )
    private String aboutUs;

    @Enumerated(EnumType.STRING)
    @Column(name = "payment_method", length = 50)
    private PaymentMethod paymentMethod;

    @Column(name = "upi_id", length = 150)
    private String upiId;

    @Column(
        name = "payment_url",
        columnDefinition = "TEXT"
    )
    private String paymentUrl;

    @Column(name = "whatsapp_number", length = 10)
    private String whatsappNumber;

    @Column(
        name = "shipping_charges",
        precision = 12,
        scale = 2
    )
    private BigDecimal shippingCharges = BigDecimal.ZERO;

    @Column(
        name = "seller_note",
        columnDefinition = "TEXT"
    )
    private String sellerNote;

    @Column(
        name = "seller_remark",
        columnDefinition = "TEXT"
    )
    private String sellerRemark;
}