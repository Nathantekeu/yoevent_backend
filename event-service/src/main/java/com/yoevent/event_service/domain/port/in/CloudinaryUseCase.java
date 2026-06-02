package com.yoevent.event_service.domain.port.in;

import java.io.InputStream;

/**
 * Input port (use case): CloudinaryUseCase.
 * Implemented by the application service CloudinaryService.
 * Uses plain Java types only — no Spring/framework dependencies in the domain.
 */
public interface CloudinaryUseCase {

    /**
     * Upload a file stream to Cloudinary under the given folder.
     *
     * @param inputStream the raw file bytes as an InputStream
     * @param originalFilename the original filename (used for content-type hints)
     * @param folder          the Cloudinary folder path
     * @return the secure URL of the uploaded resource
     */
    String upload(InputStream inputStream, String originalFilename, String folder);
}
