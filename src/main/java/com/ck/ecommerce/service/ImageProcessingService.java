package com.ck.ecommerce.service;

import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.RenderingHints;

import java.awt.image.BufferedImage;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;

import java.util.Arrays;
import java.util.Iterator;
import java.util.List;

import javax.imageio.IIOImage;
import javax.imageio.ImageIO;
import javax.imageio.ImageWriteParam;
import javax.imageio.ImageWriter;

import javax.imageio.stream.ImageOutputStream;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

@Service
public class ImageProcessingService {

	private static final long MB = 1024L * 1024L;

	@Value("${shop.banner.max-upload-size-mb}")
	private long maxUploadSizeMb;

	@Value("${shop.banner.max-processed-size-mb}")
	private long maxProcessedSizeMb;

	@Value("${shop.banner.width}")
	private int targetWidth;

	@Value("${shop.banner.height}")
	private int targetHeight;

	@Value("${shop.banner.background-color}")
	private String backgroundColor;

	@Value("${shop.banner.allowed-extensions}")
	private String allowedExtensions;

	@Value("${shop.banner.output-format}")
	private String outputFormat;

	@Value("${shop.banner.initial-quality}")
	private float initialQuality;

	@Value("${shop.banner.minimum-quality}")
	private float minimumQuality;

	@Value("${shop.banner.quality-step}")
	private float qualityStep;

	public byte[] processBanner(MultipartFile file) throws IOException {

		validateImage(file);

		// Decode image
		BufferedImage originalImage;

		try (ByteArrayInputStream input = new ByteArrayInputStream(file.getBytes())) {

			originalImage = ImageIO.read(input);
		}

		if (originalImage == null) {

			throw new IllegalArgumentException("Invalid or unsupported image file");
		}

		int originalWidth = originalImage.getWidth();

		int originalHeight = originalImage.getHeight();

		if (originalWidth <= 0 || originalHeight <= 0) {

			throw new IllegalArgumentException("Invalid image dimensions");
		}

		// Resize proportionally and add padding
		BufferedImage finalImage = resizeWithPadding(originalImage);

		// Compress to configured size
		return compressImage(finalImage);
	}

	private void validateImage(MultipartFile file) {

		if (file == null || file.isEmpty()) {

			throw new IllegalArgumentException("Banner image is required");
		}

		// Strictly below configured size
		if (file.getSize() >= maxUploadSizeMb * MB) {

			throw new IllegalArgumentException("Banner image size must be below " + maxUploadSizeMb + " MB");
		}

		String filename = file.getOriginalFilename();

		if (filename == null || !filename.contains(".")) {

			throw new IllegalArgumentException("Invalid image filename");
		}

		String extension = filename.substring(filename.lastIndexOf('.') + 1).toLowerCase();

		List<String> allowed = Arrays.stream(allowedExtensions.split(",")).map(String::trim).map(String::toLowerCase)
				.toList();

		if (!allowed.contains(extension)) {

			throw new IllegalArgumentException("Only PNG, JPEG and JPG images are allowed");
		}

		String contentType = file.getContentType();

		if (contentType == null
				|| !List.of("image/png", "image/jpeg", "image/jpg").contains(contentType.toLowerCase())) {

			throw new IllegalArgumentException("Only PNG, JPEG and JPG images are allowed");
		}
	}

	private BufferedImage resizeWithPadding(BufferedImage originalImage) {

		int originalWidth = originalImage.getWidth();

		int originalHeight = originalImage.getHeight();

		// Calculate scale without cropping
		double scale = Math.min((double) targetWidth / originalWidth, (double) targetHeight / originalHeight);

		int newWidth = Math.max(1, (int) Math.round(originalWidth * scale));

		int newHeight = Math.max(1, (int) Math.round(originalHeight * scale));

		// Create final canvas
		BufferedImage finalImage = new BufferedImage(targetWidth, targetHeight, BufferedImage.TYPE_INT_RGB);

		Graphics2D graphics = finalImage.createGraphics();

		try {

			// White background
			graphics.setColor(Color.decode(backgroundColor));

			graphics.fillRect(0, 0, targetWidth, targetHeight);

			// High-quality resizing
			graphics.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BICUBIC);

			graphics.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);

			graphics.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

			// Center image
			int x = (targetWidth - newWidth) / 2;

			int y = (targetHeight - newHeight) / 2;

			graphics.drawImage(originalImage, x, y, newWidth, newHeight, null);

		} finally {

			graphics.dispose();
		}

		return finalImage;
	}

	private byte[] compressImage(BufferedImage image) throws IOException {

		if (qualityStep <= 0 || minimumQuality <= 0 || initialQuality > 1 || minimumQuality > initialQuality) {

			throw new IllegalStateException("Invalid banner compression configuration");
		}

		long maxBytes = maxProcessedSizeMb * MB;

		float quality = initialQuality;

		while (true) {

			byte[] compressed = writeCompressedImage(image, quality);

			if (compressed.length <= maxBytes) {

				return compressed;
			}

			if (quality <= minimumQuality) {

				break;
			}

			quality = Math.max(minimumQuality, quality - qualityStep);
		}

		throw new IllegalArgumentException("Unable to reduce banner image size below " + maxProcessedSizeMb + " MB");
	}

	private byte[] writeCompressedImage(BufferedImage image, float quality) throws IOException {

		Iterator<ImageWriter> writers = ImageIO.getImageWritersByFormatName(outputFormat);

		if (!writers.hasNext()) {

			throw new IllegalStateException("Unsupported output image format: " + outputFormat);
		}

		ImageWriter writer = writers.next();

		try (ByteArrayOutputStream output = new ByteArrayOutputStream();
				ImageOutputStream imageOutput = ImageIO.createImageOutputStream(output)) {

			writer.setOutput(imageOutput);

			ImageWriteParam param = writer.getDefaultWriteParam();

			param.setCompressionMode(ImageWriteParam.MODE_EXPLICIT);

			param.setCompressionQuality(quality);

			writer.write(null, new IIOImage(image, null, null), param);

			imageOutput.flush();

			return output.toByteArray();

		} finally {

			writer.dispose();
		}
	}
}