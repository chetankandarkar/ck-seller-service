package com.ck.ecommerce.dto;

import com.ck.ecommerce.enums.SellerLoginStatus;

import lombok.Data;

@Data
public class UpdateSellerStatusRequest {

    private String mobile;
    
    private SellerLoginStatus sellerStatus;


}