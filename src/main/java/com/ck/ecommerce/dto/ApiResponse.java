package com.ck.ecommerce.dto;

public class ApiResponse {

    private boolean status;
    private String message;
    private String sellerStatus;

    public ApiResponse(boolean status, String message, String sellerStatus) {
        this.status = status;
        this.message = message;
        this.sellerStatus = sellerStatus;
    }

    public boolean isStatus() {
        return status;
    }

    public String getMessage() {
        return message;
    }

    public String getSellerStatus() {
        return sellerStatus;
    }
}