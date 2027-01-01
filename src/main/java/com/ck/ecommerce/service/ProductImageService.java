package com.ck.ecommerce.service;

import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.util.Iterator;

import javax.imageio.IIOImage;
import javax.imageio.ImageIO;
import javax.imageio.ImageWriteParam;
import javax.imageio.ImageWriter;
import javax.imageio.stream.ImageOutputStream;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

@Service
public class ProductImageService {

	@Value("${product.image.width}")
	private int targetWidth;

	@Value("${product.image.height}")
	private int targetHeight;

	@Value("${product.image.max-upload-size}")
	private long maxUploadSize;

	@Value("${product.image.max-compressed-size}")
	private long maxCompressedSize;

	@Value("${product.image.jpeg-quality}")
	private float jpegQuality;

	public byte[] processImage(MultipartFile file) throws IOException {

		if (file == null || file.isEmpty()) {
			throw new IllegalArgumentException("Product image is empty");
		}

		if (file.getSize() >= maxUploadSize) {
			throw new IllegalArgumentException("Product image must be below 100 MB");
		}

		String contentType = file.getContentType();

		if (contentType == null || !(contentType.equalsIgnoreCase("image/png")
				|| contentType.equalsIgnoreCase("image/jpeg") || contentType.equalsIgnoreCase("image/jpg"))) {

			throw new IllegalArgumentException("Only PNG, JPEG and JPG images are allowed");
		}

		BufferedImage original = ImageIO.read(file.getInputStream());

		if (original == null) {
			throw new IllegalArgumentException("Invalid product image");
		}

		BufferedImage canvas = new BufferedImage(targetWidth, targetHeight, BufferedImage.TYPE_INT_RGB);

		Graphics2D graphics = canvas.createGraphics();

		try {
			graphics.setColor(Color.WHITE);
			graphics.fillRect(0, 0, targetWidth, targetHeight);

			graphics.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BICUBIC);

			graphics.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);

			graphics.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

			double scale = Math.min((double) targetWidth / original.getWidth(),
					(double) targetHeight / original.getHeight());

			int scaledWidth = Math.max(1, (int) Math.round(original.getWidth() * scale));

			int scaledHeight = Math.max(1, (int) Math.round(original.getHeight() * scale));

			int x = (targetWidth - scaledWidth) / 2;
			int y = (targetHeight - scaledHeight) / 2;

			graphics.drawImage(original, x, y, scaledWidth, scaledHeight, null);

		} finally {
			graphics.dispose();
		}

		byte[] compressed = compressJpeg(canvas);

		if (compressed.length > maxCompressedSize) {
			throw new IOException("Unable to compress product image below 20 MB");
		}

		return compressed;
	}

	private byte[] compressJpeg(BufferedImage image) throws IOException {

		Iterator<ImageWriter> writers = ImageIO.getImageWritersByFormatName("jpg");

		if (!writers.hasNext()) {
			throw new IOException("JPEG writer not available");
		}

		ImageWriter writer = writers.next();

		try (ByteArrayOutputStream output = new ByteArrayOutputStream()) {

			try (ImageOutputStream imageOutput = ImageIO.createImageOutputStream(output)) {

				writer.setOutput(imageOutput);

				ImageWriteParam params = writer.getDefaultWriteParam();

				params.setCompressionMode(ImageWriteParam.MODE_EXPLICIT);

				params.setCompressionQuality(jpegQuality);

				writer.write(null, new IIOImage(image, null, null), params);

				imageOutput.flush();
			}

			return output.toByteArray();

		} finally {
			writer.dispose();
		}
	}
}