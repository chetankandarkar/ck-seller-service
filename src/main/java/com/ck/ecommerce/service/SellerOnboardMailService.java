package com.ck.ecommerce.service;

import com.ck.ecommerce.event.SellerOnboardEvent;

public interface SellerOnboardMailService {

	void sendLoginDetails(SellerOnboardEvent event);

}
