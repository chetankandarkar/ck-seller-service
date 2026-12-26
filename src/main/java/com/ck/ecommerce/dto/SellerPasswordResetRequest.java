package com.ck.ecommerce.dto;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class SellerPasswordResetRequest {

    private String mobile;
    private String oldpassword;
    private String newpassword;
}