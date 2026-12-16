package com.ck.ecommerce.repository;

import com.ck.ecommerce.entity.SellerEnquiry;
import org.springframework.data.jpa.repository.JpaRepository;

public interface SellerEnquiryRepository
        extends JpaRepository<SellerEnquiry, String> {

}