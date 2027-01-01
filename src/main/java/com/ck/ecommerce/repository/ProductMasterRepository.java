package com.ck.ecommerce.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.ck.ecommerce.entity.ProductMaster;

@Repository
public interface ProductMasterRepository extends JpaRepository<ProductMaster, Long> {

	List<ProductMaster> findBySellerMobileAndCategoryId(String sellerMobile, Long categoryId);

	@Query(value = """
			SELECT product_name
			FROM product_master
			WHERE seller_mobile = :mobile
			  AND category_id = :categoryId
			""", nativeQuery = true)
	List<String> findProductNamesByCategory(@Param("mobile") String mobile, @Param("categoryId") Long categoryId);

	List<ProductMaster> findBySellerMobileAndIsDeletedFalseOrderByProductIdDesc(String sellerMobile);

	long countBySellerMobileAndIsDeletedFalse(String sellerMobile);

	List<ProductMaster> findBySellerMobileAndIsDeletedFalseOrderByCreatedAtDesc(String sellerMobile);

	Optional<ProductMaster> findByProductIdAndSellerMobileAndIsDeletedFalse(Long productId, String sellerMobile);
}