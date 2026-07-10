package com.yoevent.auth_service.application.service;

import com.yoevent.auth_service.domain.model.MediaAsset;
import com.yoevent.auth_service.domain.model.Tenant;
import com.yoevent.auth_service.domain.model.User;
import com.yoevent.auth_service.domain.port.in.MediaUseCase;
import com.yoevent.auth_service.domain.port.out.CloudinaryPort;
import com.yoevent.auth_service.domain.port.out.MediaRepositoryPort;
import com.yoevent.auth_service.domain.port.out.TenantRepositoryPort;
import com.yoevent.auth_service.domain.port.out.UserRepositoryPort;
import com.yoevent.auth_service.infrastructure.exception.ResourceNotFoundException;
import com.yoevent.common.exception.ForbiddenException;
import com.yoevent.common.tenant.TenantContext;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class MediaService implements MediaUseCase {

    private final CloudinaryPort cloudinaryPort;
    private final MediaRepositoryPort mediaRepository;
    private final TenantRepositoryPort tenantRepository;
    private final UserRepositoryPort userRepository;

    @Override
    @Transactional
    public String uploadTenantLogo(UUID tenantId, byte[] content, String originalFilename, String mimeType) {
        Tenant tenant = tenantRepository.findById(tenantId)
                .orElseThrow(() -> new ResourceNotFoundException("Tenant not found: " + tenantId));

        String url = cloudinaryPort.upload(content, originalFilename, "tenants/logos");
        saveMediaAsset(tenantId, "TENANT", tenantId, "LOGO", url, mimeType, content.length);
        tenant.setLogo(url);
        tenantRepository.save(tenant);
        return url;
    }

    @Override
    @Transactional
    public String uploadTenantBanner(UUID tenantId, byte[] content, String originalFilename, String mimeType) {
        Tenant tenant = tenantRepository.findById(tenantId)
                .orElseThrow(() -> new ResourceNotFoundException("Tenant not found: " + tenantId));

        String url = cloudinaryPort.upload(content, originalFilename, "tenants/banners");
        saveMediaAsset(tenantId, "TENANT", tenantId, "BANNER", url, mimeType, content.length);
        tenant.setBannerUrl(url);
        tenantRepository.save(tenant);
        return url;
    }

    @Override
    @Transactional
    public String uploadUserAvatar(UUID userId, byte[] content, String originalFilename, String mimeType) {
        if (!TenantContext.isSuperAdminBypass()) {
            String ctxUser = TenantContext.getUserId();
            if (ctxUser == null || !ctxUser.equals(userId.toString())) {
                throw new ForbiddenException("Cannot upload avatar for another user");
            }
        }

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found: " + userId));

        String url = cloudinaryPort.upload(content, originalFilename, "users/avatars");
        if (user.getTenantId() != null && tenantRepository.existsById(user.getTenantId())) {
            saveMediaAsset(user.getTenantId(), "USER", userId, "AVATAR", url, mimeType, content.length);
        }
        user.setAvatar(url);
        userRepository.save(user);
        return url;
    }

    private void saveMediaAsset(UUID tenantId, String ownerType, UUID ownerId,
                                String assetType, String url, String mimeType, int fileSize) {
        mediaRepository.save(MediaAsset.builder()
                .tenantId(tenantId)
                .ownerType(ownerType)
                .ownerId(ownerId)
                .assetType(assetType)
                .url(url)
                .mimeType(mimeType)
                .fileSizeBytes((long) fileSize)
                .createdAt(LocalDateTime.now())
                .build());
    }
}
