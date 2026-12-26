package com.ck.ecommerce.config;

import com.ck.ecommerce.entity.AppConfig;
import com.ck.ecommerce.repository.AppConfigRepository;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;

@Slf4j
@Component
@RequiredArgsConstructor
public class GoogleScriptUrlCache {

    private final AppConfigRepository appConfigRepository;

    private static final ConcurrentHashMap<String, String> URL_CACHE =
            new ConcurrentHashMap<>();

    // Load cache after application startup
    @EventListener(ApplicationReadyEvent.class)
    public void loadCacheOnStartup() {
        refreshCache();
    }

    // Refresh all URLs from database
    public synchronized int refreshCache() {

        List<AppConfig> configs = appConfigRepository.findAll();

        Map<String, String> updatedUrls = configs.stream()
                .filter(config -> config.getConfigKey() != null)
                .filter(config -> config.getConfigValue() != null)
                .collect(Collectors.toMap(
                        AppConfig::getConfigKey,
                        AppConfig::getConfigValue
                ));

        URL_CACHE.putAll(updatedUrls);

        // Remove keys deleted from database
        URL_CACHE.keySet().retainAll(updatedUrls.keySet());

        log.info("Google Script URL cache refreshed. Total URLs: {}",
                URL_CACHE.size());

        return URL_CACHE.size();
    }

    // Get URL using its configuration key
    public String getUrl(String key) {

        String url = URL_CACHE.get(key);

        if (url == null || url.isBlank()) {
            throw new IllegalStateException(
                    "Google Script URL not found in cache: " + key
            );
        }

        return url;
    }

    // Get current cache size
    public int getCacheSize() {
        return URL_CACHE.size();
    }

    // Get a snapshot of cached URLs
    public Map<String, String> getAllUrls() {
        return Map.copyOf(URL_CACHE);
    }
}