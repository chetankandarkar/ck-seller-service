package com.ck.ecommerce.enums;

public enum SellerLoginStatus {

    SELLER_WITHOUT_ENQUIERY(
            "00", "SELLER_WITHOUT_ENQUIERY", "seller.login.without.enquiry"),

    SELLER_WITH_ENQUIERY(
            "01", "SELLER_WITH_ENQUIERY", "seller.login.with.enquiry"),

    PASSWORD_INCORRECT(
            "02", "PASSWORD_INCORRECT", "seller.login.password.incorrect"),

    NEW_SELLER(
            "03", "NEW_SELLER", "seller.login.new.seller"),

    SELLER_PAYMENT_PENDING(
            "04", "SELLER_PAYMENT_PENDING", "seller.login.payment.pending"),

    PAYMENT_CONFIRMATION_PENDING(
            "05", "PAYMENT_CONFIRMATION_PENDING", "seller.login.payment.confirmation.pending"),

    ACTIVE(
            "06", "ACTIVE", "seller.login.active"),

    TOPUP_AMOUNT_PENDING(
            "07", "TOPUP_AMOUNT_PENDING", "seller.login.topup.pending"),

    TOPUP_AMOUNT_CONFIRMATION_PENDING(
            "08", "TOPUP_AMOUNT_CONFIRMATION_PENDING", "seller.login.topup.confirmation.pending"),

    MONTHLY_PAYMENT_DUE(
            "09", "MONTHLY_PAYMENT_DUE", "seller.login.monthly.payment.due"),

    MONTHLY_PAYMENT_INCOMPLETE(
            "10", "MONTHLY_PAYMENT_INCOMPLETE", "seller.login.monthly.payment.incomplete"),

    ACCOUNT_LOCKED(
            "11", "ACCOUNT_LOCKED", "seller.login.account.locked"),

    INVALID(
            "12", "INVALID", "seller.login.invalid"),
	
    ADDITIONAL_AMOUNT_PENDING(
            "13", "ADDITIONAL_AMOUNT_PENDING", "seller.login.additional.pending"),

    ADDITIONAL_AMOUNT_CONFIRMATION_PENDING(
            "14", "ADDITIONAL_AMOUNT_CONFIRMATION_PENDING", "seller.login.addtional.confirmation.pending");

    private final String responseCode;
    private final String sellerStatus;
    private final String messageKey;

    SellerLoginStatus(String responseCode, String sellerStatus, String messageKey) {
        this.responseCode = responseCode;
        this.sellerStatus = sellerStatus;
        this.messageKey = messageKey;
    }

    public String getResponseCode() {
        return responseCode;
    }

    public String getSellerStatus() {
        return sellerStatus;
    }

    public String getMessageKey() {
        return messageKey;
    }

    public static SellerLoginStatus fromSellerStatus(String status) {

        if (status == null || status.isBlank()) {
            return INVALID;
        }

        try {
            return SellerLoginStatus.valueOf(status.trim().toUpperCase());
        } catch (IllegalArgumentException exception) {
            return INVALID;
        }
    }
}
