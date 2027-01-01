package com.ck.ecommerce.service;

import java.io.IOException;
import java.util.HashMap;
import java.util.Map;

import org.springframework.stereotype.Service;

import com.cloudinary.Cloudinary;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class CloudinaryService {

	private final Cloudinary cloudinary;

	public String uploadSellerBanner(String mobile, byte[] imageBytes) throws IOException {

		// Cloudinary public ID
		String publicId = mobile + "/" + mobile + "_banner";

		Map<String, Object> options = new HashMap<>();

		// Create / organize seller folder
		options.put("asset_folder", mobile);

		options.put("public_id", publicId);

		options.put("resource_type", "image");

		options.put("overwrite", true);

		options.put("invalidate", true);
		options.put("format", "jpg");

		Map<?, ?> result = cloudinary.uploader().upload(imageBytes, options);

		Object secureUrl = result.get("secure_url");

		if (secureUrl == null) {
			throw new IOException("Cloudinary did not return image URL");
		}

		return secureUrl.toString();
	}

	public void deleteSellerBanner(String mobile) throws IOException {

		String publicId = mobile + "/" + mobile + "_banner";

		Map<String, Object> options = new HashMap<>();

		options.put("resource_type", "image");

		options.put("invalidate", true);

		cloudinary.uploader().destroy(publicId, options);
	}
	
	public String uploadSellerProductImage(
	        String mobile,
	        Long productId,
	        byte[] imageBytes) throws IOException {

	    String publicId = mobile + "/" + productId;

	    Map<String, Object> options = new HashMap<>();

	    options.put("asset_folder", mobile);
	    options.put("public_id", publicId);
	    options.put("resource_type", "image");
	    options.put("overwrite", true);
	    options.put("invalidate", true);
	    options.put("format", "jpg");

	    Map<?, ?> result = cloudinary.uploader().upload(
	            imageBytes,
	            options
	    );

	    Object secureUrl = result.get("secure_url");

	    if (secureUrl == null) {
	        throw new IOException(
	                "Cloudinary did not return product image URL"
	        );
	    }

	    return secureUrl.toString();
	}

	public void deleteSellerProductImage(
	        String mobile,
	        Long productId) throws IOException {

	    String publicId = mobile + "/" + productId;

	    Map<String, Object> options = new HashMap<>();

	    options.put("resource_type", "image");
	    options.put("invalidate", true);

	    cloudinary.uploader().destroy(publicId, options);
	}
}