package com.ck.ecommerce.service.impl;

import java.util.EnumSet;
import java.util.List;
import java.util.Set;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.cache.Cache;
import org.springframework.cache.CacheManager;
import org.springframework.context.event.EventListener;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.ck.ecommerce.entity.SellerMaster;
import com.ck.ecommerce.enums.SellerLoginStatus;
import com.ck.ecommerce.repository.SellerMasterRepository;

@Service
public class SellerStatusCacheService {

	private static final Logger log = LoggerFactory.getLogger(SellerStatusCacheService.class);

	private static final String CACHE_NAME = "sellerStatus";

	private static final Set<SellerLoginStatus> ACTIVE_STATUSES = EnumSet.of(SellerLoginStatus.ACTIVE,
			SellerLoginStatus.TOPUP_AMOUNT_PENDING, SellerLoginStatus.TOPUP_AMOUNT_CONFIRMATION_PENDING,
			SellerLoginStatus.MONTHLY_PAYMENT_DUE, SellerLoginStatus.ADDITIONAL_AMOUNT_PENDING,
			SellerLoginStatus.ADDITIONAL_AMOUNT_CONFIRMATION_PENDING);

	private final CacheManager cacheManager;
	private final SellerMasterRepository sellerMasterRepository;

	public SellerStatusCacheService(CacheManager cacheManager, SellerMasterRepository sellerMasterRepository) {

		this.cacheManager = cacheManager;
		this.sellerMasterRepository = sellerMasterRepository;
	}

	private Cache getSellerStatusCache() {

		Cache cache = cacheManager.getCache(CACHE_NAME);

		if (cache == null) {
			throw new IllegalStateException("Seller status cache is not configured");
		}

		return cache;
	}

	// Load cache automatically after application startup
	@EventListener(ApplicationReadyEvent.class)
	public void loadCacheOnStartup() {

		try {
			int count = refreshAllSellerStatus();

			log.info("Seller status cache loaded successfully. Total sellers: {}", count);

		} catch (Exception exception) {

			log.error("Unable to load seller status cache during startup. " + "Application will continue running.",
					exception);
		}
	}

	// Refresh all seller statuses
	@Transactional(readOnly = true)
	public int refreshAllSellerStatus() {

		// Fetch database records before clearing existing cache
		List<SellerMaster> sellers = sellerMasterRepository.findAll();

		Cache cache = getSellerStatusCache();

		cache.clear();

		int count = 0;

		for (SellerMaster seller : sellers) {

			if (seller.getMobile() != null && seller.getSellerStatus() != null) {

				cache.put(seller.getMobile(), seller.getSellerStatus());

				count++;
			}
		}

		return count;
	}

	// Refresh seller status by mobile
	@Transactional(readOnly = true)
	public boolean refreshSellerStatus(String mobile) {

		Cache cache = getSellerStatusCache();

		SellerMaster seller = sellerMasterRepository.findById(mobile).orElse(null);

		if (seller == null || seller.getSellerStatus() == null) {

			cache.evict(mobile);
			return false;
		}

		cache.put(mobile, seller.getSellerStatus());

		return true;
	}

	// Get seller status from Redis; fallback to database
	public String getStatusFromCache(String mobile) {

		Cache cache = getSellerStatusCache();

		String status = cache.get(mobile, String.class);

		if (status != null) {
			return status;
		}

		SellerMaster seller = sellerMasterRepository.findById(mobile).orElse(null);

		if (seller == null || seller.getSellerStatus() == null) {
			return null;
		}

		status = seller.getSellerStatus();

		// Populate Redis after cache miss
		cache.put(mobile, status);

		return status;
	}

	// Check whether seller is active
	public boolean isSellerActive(String mobile) {

		String status = getStatusFromCache(mobile);

		SellerLoginStatus sellerStatus = SellerLoginStatus.fromSellerStatus(status);

		return ACTIVE_STATUSES.contains(sellerStatus);
	}
}