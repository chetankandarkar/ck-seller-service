package com.ck.ecommerce.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.transaction.annotation.Transactional;

import com.ck.ecommerce.entity.SellerPaymentHistory;

public interface SellerPaymentHistoryRepository
        extends JpaRepository<SellerPaymentHistory, String> {

    List<SellerPaymentHistory> findByMobile(String mobile);
    
    Optional<SellerPaymentHistory> findByPaymentIdAndMobile(
            String paymentId, String mobile);
    
    Optional<SellerPaymentHistory> findByPaymentId(String paymentId);
    
    boolean existsByMobileAndAdminConfirmation(
            String mobile,
            String adminConfirmation
    );
    
    @Modifying
    @Transactional
    @Query("""
        UPDATE SellerPaymentHistory p
        SET p.billSentCount = COALESCE(p.billSentCount, 0) + 1
        WHERE p.paymentId = :paymentId
    """)
    int incrementBillSentCount(@Param("paymentId") String paymentId);

}