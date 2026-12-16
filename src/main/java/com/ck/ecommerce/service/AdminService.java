package com.ck.ecommerce.service;

import com.ck.ecommerce.dto.SellerOnboardRequest;
import com.ck.ecommerce.dto.ApiResponse;

public interface AdminService {

    ApiResponse sellerOnboard(SellerOnboardRequest request);
}