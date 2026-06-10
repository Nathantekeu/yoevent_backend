package com.yoevent.auth_service.infrastructure.adapter;

import com.yoevent.auth_service.application.service.CloudinaryService;
import com.yoevent.auth_service.domain.port.out.CloudinaryPort;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.io.ByteArrayInputStream;

@Component
@RequiredArgsConstructor
public class CloudinaryAdapter implements CloudinaryPort {

    private final CloudinaryService cloudinaryService;

    @Override
    public String upload(byte[] content, String originalFilename, String folder) {
        return cloudinaryService.upload(new ByteArrayInputStream(content), originalFilename, folder);
    }
}
