package com.ck.ecommerce.repository;

import com.ck.ecommerce.entity.SellerPaymentHistory;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface SellerPaymentHistoryRepository
        extends JpaRepository<SellerPaymentHistory, String> {

    List<SellerPaymentHistory> findByMobile(String mobile);
    
    Optional<SellerPaymentHistory> findByPaymentIdAndMobile(
            String paymentId, String mobile);
    
    Optional<SellerPaymentHistory> findByPaymentId(String paymentId);

}