package com.occasion.service;

import com.google.zxing.BarcodeFormat;
import com.google.zxing.EncodeHintType;
import com.google.zxing.WriterException;
import com.google.zxing.client.j2se.MatrixToImageWriter;
import com.google.zxing.common.BitMatrix;
import com.google.zxing.qrcode.QRCodeWriter;
import com.google.zxing.qrcode.decoder.ErrorCorrectionLevel;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.EnumMap;
import java.util.Map;

@Service
public class QrCodeService {

    private static final int DEFAULT_QR_SIZE = 320;

    @Value("${app.upload.dir:uploads}")
    private String uploadDir;

    @Value("${app.base-url:http://localhost:8080}")
    private String baseUrl;

    public String generateAndSaveQrCode(String slug) {
        String cleanBaseUrl = baseUrl.endsWith("/")
                ? baseUrl.substring(0, baseUrl.length() - 1)
                : baseUrl;
        String shareUrl = cleanBaseUrl + "/p/" + slug;

        try {
            Path qrDirectory = Paths.get(uploadDir, "qr").toAbsolutePath().normalize();
            Files.createDirectories(qrDirectory);

            String fileName = slug + ".png";
            Path targetPath = qrDirectory.resolve(fileName);

            byte[] qrBytes = generateQrCodeBytes(shareUrl, DEFAULT_QR_SIZE, DEFAULT_QR_SIZE);
            Files.write(targetPath, qrBytes);

            return "/uploads/qr/" + fileName;
        } catch (IOException ex) {
            throw new IllegalStateException("Failed to save QR code image for slug: " + slug, ex);
        }
    }

    public byte[] generateQrCodeBytes(String targetUrl, int width, int height) {
        try {
            Map<EncodeHintType, Object> hints = new EnumMap<>(EncodeHintType.class);
            hints.put(EncodeHintType.ERROR_CORRECTION, ErrorCorrectionLevel.M);
            hints.put(EncodeHintType.CHARACTER_SET, "UTF-8");
            hints.put(EncodeHintType.MARGIN, 1);

            QRCodeWriter qrCodeWriter = new QRCodeWriter();
            BitMatrix bitMatrix = qrCodeWriter.encode(targetUrl, BarcodeFormat.QR_CODE, width, height, hints);

            ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
            MatrixToImageWriter.writeToStream(bitMatrix, "PNG", outputStream);
            return outputStream.toByteArray();
        } catch (WriterException | IOException ex) {
            throw new IllegalStateException("Failed to generate QR code bytes", ex);
        }
    }

    public void deleteQrCode(String slug) {
        try {
            Path targetPath = Paths.get(uploadDir, "qr", slug + ".png").toAbsolutePath().normalize();
            Files.deleteIfExists(targetPath);
        } catch (IOException ex) {
            throw new IllegalStateException("Failed to delete QR code image for slug: " + slug, ex);
        }
    }
}