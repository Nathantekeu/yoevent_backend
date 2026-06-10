package com.yoevent.auth_service.domain.port.in;

import java.util.UUID;

public interface MediaUseCase {
    String uploadTenantLogo(UUID tenantId, byte[] content, String originalFilename, String mimeType);
    String uploadTenantBanner(UUID tenantId, byte[] content, String originalFilename, String mimeType);
    String uploadUserAvatar(UUID userId, byte[] content, String originalFilename, String mimeType);
}
