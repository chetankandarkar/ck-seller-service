package com.ck.ecommerce.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.ck.ecommerce.entity.CategoryMaster;

@Repository
public interface CategoryMasterRepository extends JpaRepository<CategoryMaster, Long> {

	List<CategoryMaster> findBySellerMobileOrderByCategoryIdAsc(String sellerMobile);

	Optional<CategoryMaster> findBySellerMobileAndCategoryNameIgnoreCase(String sellerMobile, String categoryName);

	Optional<CategoryMaster> findByCategoryIdAndSellerMobile(Long categoryId, String sellerMobile);

	long countBySellerMobile(String sellerMobile);

	boolean existsByCategoryIdAndSellerMobile(Long categoryId, String sellerMobile);

}