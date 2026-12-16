
package com.ck.ecommerce.util;

import org.springframework.web.multipart.MultipartFile;

import javax.imageio.ImageIO;
import javax.imageio.ImageWriter;
import javax.imageio.IIOImage;
import javax.imageio.stream.ImageOutputStream;
import java.awt.image.BufferedImage;
import java.io.*;
import java.util.Iterator;
import java.util.Locale;

public class ImageUtil {

    private static final long MAX_SIZE = 50L * 1024 * 1024;

    public static byte[] validateAndCompress(MultipartFile file)
            throws Exception {

        if (file == null || file.isEmpty()) {
            return null;
        }

        String filename = file.getOriginalFilename();

        if (filename == null) {
            throw new IllegalArgumentException("Invalid image filename");
        }

        String extension = filename.substring(
                filename.lastIndexOf('.') + 1
        ).toLowerCase(Locale.ROOT);

        if (!extension.matches("jpg|jpeg|png")) {
            throw new IllegalArgumentException(
                    "Only JPG, JPEG and PNG images are allowed"
            );
        }

        byte[] originalBytes = file.getBytes();

        // Verify actual image content, not just extension
        BufferedImage image = ImageIO.read(
                new ByteArrayInputStream(originalBytes)
        );

        if (image == null) {
            throw new IllegalArgumentException("Invalid image file");
        }

        if (originalBytes.length <= MAX_SIZE) {
            return originalBytes;
        }

        // Compress oversized images into JPEG
        double scale = 1.0;
        float quality = 0.85f;

        for (int i = 0; i < 30; i++) {

            int width = Math.max(1, (int) (image.getWidth() * scale));
            int height = Math.max(1, (int) (image.getHeight() * scale));

            BufferedImage resized = new BufferedImage(
                    width,
                    height,
                    BufferedImage.TYPE_INT_RGB
            );

            java.awt.Graphics2D graphics = resized.createGraphics();

            graphics.setColor(java.awt.Color.WHITE);
            graphics.fillRect(0, 0, width, height);

            graphics.setRenderingHint(
                    java.awt.RenderingHints.KEY_INTERPOLATION,
                    java.awt.RenderingHints.VALUE_INTERPOLATION_BILINEAR
            );

            graphics.drawImage(image, 0, 0, width, height, null);
            graphics.dispose();

            byte[] compressed = compressJpeg(resized, quality);

            if (compressed.length <= MAX_SIZE) {
                return compressed;
            }

            if (quality > 0.30f) {
                quality -= 0.10f;
            } else {
                scale *= 0.75;
                quality = 0.75f;
            }
        }

        throw new IllegalArgumentException(
                "Unable to compress image below 50 MB"
        );
    }

    private static byte[] compressJpeg(
            BufferedImage image, float quality) throws IOException {

        ByteArrayOutputStream output = new ByteArrayOutputStream();

        Iterator<ImageWriter> writers =
                ImageIO.getImageWritersByFormatName("jpeg");

        if (!writers.hasNext()) {
            throw new IOException("JPEG encoder unavailable");
        }

        ImageWriter writer = writers.next();

        try (ImageOutputStream ios =
                     ImageIO.createImageOutputStream(output)) {

            writer.setOutput(ios);

            javax.imageio.ImageWriteParam params =
                    writer.getDefaultWriteParam();

            params.setCompressionMode(
                    javax.imageio.ImageWriteParam.MODE_EXPLICIT
            );

            params.setCompressionQuality(quality);

            writer.write(
                    null,
                    new IIOImage(image, null, null),
                    params
            );

        } finally {
            writer.dispose();
        }

        return output.toByteArray();
    }
}