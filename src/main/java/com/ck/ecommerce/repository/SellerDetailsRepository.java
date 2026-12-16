package com.ck.ecommerce.repository;

import com.ck.ecommerce.entity.SellerDetails;
import org.springframework.data.jpa.repository.JpaRepository;

public interface SellerDetailsRepository
        extends JpaRepository<SellerDetails, String> {
}
