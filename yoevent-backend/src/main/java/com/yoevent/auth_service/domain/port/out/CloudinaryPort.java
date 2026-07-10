package com.yoevent.auth_service.domain.port.out;

public interface CloudinaryPort {
    String upload(byte[] content, String originalFilename, String folder);
}
