package com.ck.ecommerce.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.ck.ecommerce.entity.ShopMaster;

public interface ShopMasterRepository
        extends JpaRepository<ShopMaster, String> {

}