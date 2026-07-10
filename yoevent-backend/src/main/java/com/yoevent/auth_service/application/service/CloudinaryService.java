package com.yoevent.auth_service.application.service;

import com.cloudinary.Cloudinary;
import com.cloudinary.utils.ObjectUtils;
import com.yoevent.auth_service.infrastructure.exception.BadRequestException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.io.InputStream;
import java.util.Map;

/**
 * Application service for Cloudinary media uploads.
 * Accepts plain Java {@link InputStream} — callers in the infrastructure
 * layer are responsible for converting Spring's MultipartFile to an InputStream.
 */
@Service("authCloudinaryService")
@RequiredArgsConstructor
@Slf4j
public class CloudinaryService {

    private final Cloudinary cloudinary;

    private static final long MAX_FILE_SIZE = 10 * 1024 * 1024L;

    /**
     * Upload an image to Cloudinary and return the secure URL.
     *
     * @param inputStream      raw file bytes
     * @param originalFilename used for logging/hints
     * @param folder           Cloudinary folder (e.g. "tenants/logos")
     * @return the uploaded file's secure URL
     */
    public String upload(InputStream inputStream, String originalFilename, String folder) {
        try {
            byte[] bytes = inputStream.readAllBytes();
            if (bytes.length == 0) {
                throw new BadRequestException("No file provided");
            }
            if (bytes.length > MAX_FILE_SIZE) {
                throw new BadRequestException("File size exceeds 10 MB limit");
            }
            Map<?, ?> result = cloudinary.uploader().upload(
                    bytes,
                    ObjectUtils.asMap(
                            "folder", folder,
                            "resource_type", "image",
                            "overwrite", false
                    )
            );
            return (String) result.get("secure_url");
        } catch (IOException e) {
            log.error("Cloudinary upload failed for {}", originalFilename, e);
            throw new BadRequestException("Image upload failed: " + e.getMessage());
        }
    }
}