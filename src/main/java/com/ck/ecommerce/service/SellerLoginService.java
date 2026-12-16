
package com.ck.ecommerce.service;

import com.ck.ecommerce.dto.SellerLoginRequest;
import com.ck.ecommerce.dto.SellerLoginResponse;

public interface SellerLoginService {

    SellerLoginResponse sellerLogin(SellerLoginRequest request);
}
