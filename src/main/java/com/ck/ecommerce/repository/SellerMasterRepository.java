package com.ck.ecommerce.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.ck.ecommerce.entity.SellerMaster;

import jakarta.persistence.LockModeType;

public interface SellerMasterRepository extends JpaRepository<SellerMaster, String> {

	boolean existsByShopNameIgnoreCaseAndMobileNot(String shopName, String mobile);

	boolean existsByShopNameIgnoreCase(String shopName);

	@Lock(LockModeType.PESSIMISTIC_WRITE)
	@Query("""
			    SELECT s FROM SellerMaster s
			    WHERE s.mobile = :mobile
			""")
	Optional<SellerMaster> findByMobileForUpdate(@Param("mobile") String mobile);

	@Modifying
	@Query("""
			    UPDATE SellerMaster s
			    SET s.isCategoryAdded = 'Y'
			    WHERE s.mobile = :mobile
			    AND s.isCategoryAdded = 'N'
			""")
	int markCategoryAdded(@Param("mobile") String mobile);

	@Modifying
	@Query("""
			    UPDATE SellerMaster s
			    SET s.shopName = :shopName,
			        s.isShopDetails = 'Y'
			    WHERE s.mobile = :mobile
			      AND s.isShopDetails = 'N'
			""")
	int updateFirstShopDetails(@Param("mobile") String mobile, @Param("shopName") String shopName);

	@Modifying
	@Query("""
			    UPDATE SellerMaster s
			    SET s.shopName = :shopName
			    WHERE s.mobile = :mobile
			      AND (
			          s.shopName IS NULL
			          OR s.shopName <> :shopName
			      )
			""")
	int updateSellerShopName(@Param("mobile") String mobile, @Param("shopName") String shopName);

	@Query("""
			    SELECT COUNT(s) > 0
			    FROM SellerMaster s
			    WHERE LOWER(s.shopName) = LOWER(:shopName)
			      AND s.mobile <> :mobile
			""")
	boolean existsByShopNameIgnoreCaseAndDifferentMobile(@Param("shopName") String shopName,
			@Param("mobile") String mobile);
}