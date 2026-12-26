
package com.ck.ecommerce.service;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.Base64;
import java.util.HashMap;
import java.util.Map;

import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import com.ck.ecommerce.config.GoogleScriptUrlCache;

import tools.jackson.databind.ObjectMapper;

@Service
public class SellerImageUploadService {
	
    private final ObjectMapper objectMapper;

    private final HttpClient httpClient = HttpClient.newBuilder()
            .connectTimeout(Duration.ofSeconds(30))
            .followRedirects(HttpClient.Redirect.ALWAYS)
            .build();

    private final GoogleScriptUrlCache googleScriptUrlCache;

    public SellerImageUploadService(
            ObjectMapper objectMapper,
            GoogleScriptUrlCache googleScriptUrlCache) {

        this.objectMapper = objectMapper;
        this.googleScriptUrlCache = googleScriptUrlCache;
    }

    @Async("sellerImageExecutor")
    public void uploadImages(
            String mobile,
            String sellerName,
            byte[] personalPhoto,
            byte[] aadharFront,
            byte[] aadharBack) {

        try {

            Map<String, String> payload = new HashMap<>();

            payload.put("mobile", mobile);
            payload.put("seller_name", sellerName);

            payload.put(
                    "personal_photo",
                    toDataUrl(personalPhoto)
            );

            payload.put(
                    "aadhar_front_image",
                    toDataUrl(aadharFront)
            );

            payload.put(
                    "aadhar_back_image",
                    toDataUrl(aadharBack)
            );

            String json = objectMapper.writeValueAsString(payload);
            
            String imageUploadUrl = googleScriptUrlCache.getUrl("seller.images.upload.url");


            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(imageUploadUrl))
                    .timeout(Duration.ofMinutes(5))
                    .header("Content-Type", "application/json")
                    .POST(HttpRequest.BodyPublishers.ofString(json))
                    .build();

            HttpResponse<String> response = httpClient.send(
                    request,
                    HttpResponse.BodyHandlers.ofString()
            );

            if (response.statusCode() < 200 ||
                    response.statusCode() >= 300) {

                throw new RuntimeException(
                        "Google Script failed: HTTP " +
                        response.statusCode() +
                        " Response: " + response.body()
                );
            }

            System.out.println(
                    "Seller images uploaded successfully. Mobile: " + mobile
            );

        } catch (Exception e) {

            System.err.println(
                    "Seller image upload failed for " +
                    mobile + ": " + e.getMessage()
            );
        }
    }

    private String toDataUrl(byte[] image) {

        if (image == null || image.length == 0) {
            return "";
        }

        String mimeType = "image/jpeg";

        // Check PNG signature
        if (image.length >= 8 &&
                (image[0] & 0xFF) == 0x89 &&
                image[1] == 0x50 &&
                image[2] == 0x4E &&
                image[3] == 0x47 &&
                image[4] == 0x0D &&
                image[5] == 0x0A &&
                image[6] == 0x1A &&
                image[7] == 0x0A) {

            mimeType = "image/png";
        }

        String base64 = Base64.getEncoder().encodeToString(image);

        return "data:" + mimeType + ";base64," + base64;
    }
}