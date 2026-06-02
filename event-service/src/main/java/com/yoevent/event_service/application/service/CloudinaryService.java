package com.yoevent.event_service.application.service;

import com.cloudinary.Cloudinary;
import com.cloudinary.utils.ObjectUtils;
import com.yoevent.event_service.domain.port.in.CloudinaryUseCase;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.io.InputStream;
import java.util.Map;

/**
 * Application service implementing {@link CloudinaryUseCase}.
 * Bridges the domain's InputStream-based port to the Cloudinary SDK.
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class CloudinaryService implements CloudinaryUseCase {

    private final Cloudinary cloudinary;

    private static final long MAX_FILE_SIZE = 10 * 1024 * 1024L;
    private static final String[] ALLOWED_TYPES = {
        "image/jpeg", "image/png", "image/webp", "image/gif"
    };

    @Override
    public String upload(InputStream inputStream, String originalFilename, String folder) {
        try {
            byte[] bytes = inputStream.readAllBytes();
            if (bytes.length == 0) {
                throw new IllegalArgumentException("No file provided");
            }
            if (bytes.length > MAX_FILE_SIZE) {
                throw new IllegalArgumentException("File size exceeds 10 MB limit");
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
            log.error("Cloudinary upload failed", e);
            throw new RuntimeException("Image upload failed: " + e.getMessage());
        }
    }
}