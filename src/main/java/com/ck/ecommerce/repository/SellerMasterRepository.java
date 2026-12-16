package com.ck.ecommerce.repository;

import com.ck.ecommerce.entity.SellerMaster;
import org.springframework.data.jpa.repository.JpaRepository;

public interface SellerMasterRepository
        extends JpaRepository<SellerMaster, String> {
}