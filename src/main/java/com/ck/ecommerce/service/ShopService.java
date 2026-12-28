package com.ck.ecommerce.service;

import java.io.IOException;

import com.ck.ecommerce.dto.ShopDetailsRequest;
import com.ck.ecommerce.dto.ShopDetailsResponse;

public interface ShopService {

	ShopDetailsResponse addShopDetails(ShopDetailsRequest request) throws IOException;

	ShopDetailsResponse updateShopDetails(ShopDetailsRequest request) throws IOException;

	ShopDetailsResponse getShopDetails(String mobile);
}