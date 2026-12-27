package com.ck.ecommerce.controller;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.ck.ecommerce.config.GoogleScriptUrlCache;
import com.ck.ecommerce.dto.ApiResponse;
import com.ck.ecommerce.dto.CategoryCacheDto;
import com.ck.ecommerce.service.CategoryCacheService;
import com.ck.ecommerce.service.impl.SellerStatusCacheService;

import lombok.RequiredArgsConstructor;

@RestController
@RequiredArgsConstructor
@RequestMapping("/cache")
public class CacheController {

	private final GoogleScriptUrlCache googleScriptUrlCache;
	private final SellerStatusCacheService sellerStatusCacheService;
	private final CategoryCacheService categoryCacheService;

	@PostMapping("/refresh-all-config-cache")
	public ResponseEntity<Map<String, Object>> refreshCache() {

		int totalUrls = googleScriptUrlCache.refreshCache();

		Map<String, Object> response = new HashMap<>();

		response.put("status", true);
		response.put("message", "Cache refreshed successfully");
		response.put("totalUrls", totalUrls);

		return ResponseEntity.ok(response);
	}

	// Refresh all seller statuses
	@PostMapping("/refresh-all-seller-status")
	public ResponseEntity<ApiResponse<Integer>> refreshAllSellerStatus() {

		int count = sellerStatusCacheService.refreshAllSellerStatus();

		return ResponseEntity.ok(new ApiResponse<>(true, "All seller statuses refreshed successfully", count));
	}

	// Refresh seller status by mobile
	@PostMapping("/refresh-seller-status/{mobile}")
	public ResponseEntity<ApiResponse<String>> refreshSellerStatus(@PathVariable String mobile) {

		boolean refreshed = sellerStatusCacheService.refreshSellerStatus(mobile);

		if (!refreshed) {
			return ResponseEntity.status(404)
					.body(new ApiResponse<>(false, "Seller not found or seller status is unavailable", null));
		}

		String status = sellerStatusCacheService.getStatusFromCache(mobile);

		return ResponseEntity.ok(new ApiResponse<>(true, "Seller status refreshed successfully", status));
	}
	
	@PostMapping("/refresh-all-seller-category")
	public ResponseEntity<ApiResponse<Integer>> refreshAllSellerCategory() {

	    int count = categoryCacheService.refreshAllSellerCategory();

	    return ResponseEntity.ok(
	            new ApiResponse<>(
	                    true,
	                    "All seller categories refreshed successfully",
	                    count
	            )
	    );
	}

	@PostMapping("/refresh-seller-category/{mobile}")
	public ResponseEntity<ApiResponse<List<CategoryCacheDto>>> refreshSellerCategory(
	        @PathVariable String mobile) {

	    List<CategoryCacheDto> categories =
	            categoryCacheService.refreshSellerCategory(mobile);

	    return ResponseEntity.ok(
	            new ApiResponse<>(
	                    true,
	                    "Seller categories refreshed successfully",
	                    categories
	            )
	    );
	}
}