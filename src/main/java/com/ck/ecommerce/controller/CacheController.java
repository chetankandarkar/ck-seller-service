package com.ck.ecommerce.controller;

import com.ck.ecommerce.config.GoogleScriptUrlCache;

import lombok.RequiredArgsConstructor;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequiredArgsConstructor
public class CacheController {

    private final GoogleScriptUrlCache googleScriptUrlCache;

    @PostMapping("/refreshCache")
    public ResponseEntity<Map<String, Object>> refreshCache() {

        int totalUrls = googleScriptUrlCache.refreshCache();

        Map<String, Object> response = new HashMap<>();

        response.put("status", true);
        response.put("message", "Cache refreshed successfully");
        response.put("totalUrls", totalUrls);

        return ResponseEntity.ok(response);
    }
}