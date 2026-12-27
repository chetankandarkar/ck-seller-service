package com.ck.ecommerce.service;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.cache.Cache;
import org.springframework.cache.CacheManager;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.ck.ecommerce.dto.CategoryCacheDto;
import com.ck.ecommerce.entity.CategoryMaster;
import com.ck.ecommerce.repository.CategoryMasterRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class CategoryCacheService {

    private static final String CACHE_NAME = "sellerCategory";

    private final CacheManager cacheManager;
    private final CategoryMasterRepository categoryMasterRepository;

    private Cache getCategoryCache() {
        Cache cache = cacheManager.getCache(CACHE_NAME);

        if (cache == null) {
            throw new IllegalStateException("Seller category cache is not configured");
        }

        return cache;
    }

    // Refresh categories of all sellers
    @Transactional(readOnly = true)
    public int refreshAllSellerCategory() {

        List<CategoryMaster> categories = categoryMasterRepository.findAll();

        Map<String, List<CategoryCacheDto>> categoryMap = new HashMap<>();

        for (CategoryMaster category : categories) {

            categoryMap.computeIfAbsent(
                    category.getSellerMobile(),
                    key -> new ArrayList<>()
            ).add(new CategoryCacheDto(
                    category.getCategoryId(),
                    category.getCategoryName()
            ));
        }

        Cache cache = getCategoryCache();
        cache.clear();

        categoryMap.forEach(cache::put);

        return categories.size();
    }

    // Refresh categories of one seller
    @Transactional(readOnly = true)
    public List<CategoryCacheDto> refreshSellerCategory(String mobile) {

        List<CategoryMaster> categories =
                categoryMasterRepository
                        .findBySellerMobileOrderByCategoryIdDesc(mobile);

        List<CategoryCacheDto> categoryList = categories.stream()
                .map(category -> new CategoryCacheDto(
                        category.getCategoryId(),
                        category.getCategoryName()
                ))
                .toList();

        getCategoryCache().put(mobile, categoryList);

        return categoryList;
    }

    // First check Redis. If missing, fetch from DB and populate Redis.
    @SuppressWarnings("unchecked")
    @Transactional(readOnly = true)
    public List<CategoryCacheDto> getSellerCategory(String mobile) {

        Cache cache = getCategoryCache();

        Cache.ValueWrapper cachedValue = cache.get(mobile);

        if (cachedValue != null) {
            return (List<CategoryCacheDto>) cachedValue.get();
        }

        return refreshSellerCategory(mobile);
    }
}