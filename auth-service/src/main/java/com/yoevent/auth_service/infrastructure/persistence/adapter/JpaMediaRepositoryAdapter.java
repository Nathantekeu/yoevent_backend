package com.yoevent.auth_service.infrastructure.persistence.adapter;

import com.yoevent.auth_service.domain.model.MediaAsset;
import com.yoevent.auth_service.domain.port.out.MediaRepositoryPort;
import com.yoevent.auth_service.infrastructure.persistence.repository.MediaAssetRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.Optional;
import java.util.UUID;

@Component
@RequiredArgsConstructor
public class JpaMediaRepositoryAdapter implements MediaRepositoryPort {

    private final MediaAssetRepository repository;

    @Override
    public MediaAsset save(MediaAsset asset) {
        return toDomain(repository.save(toEntity(asset)));
    }

    @Override
    public Optional<MediaAsset> findById(UUID id) {
        return repository.findById(id).map(this::toDomain);
    }

    @Override
    public void deleteByTenantId(UUID tenantId) {
        repository.deleteByTenantId(tenantId);
    }

    private MediaAsset toDomain(com.yoevent.auth_service.infrastructure.persistence.entity.MediaAsset e) {
        return MediaAsset.builder()
                .assetId(e.getAssetId())
                .tenantId(e.getTenantId())
                .ownerType(e.getOwnerType())
                .ownerId(e.getOwnerId())
                .assetType(e.getAssetType())
                .url(e.getUrl())
                .publicId(e.getPublicId())
                .mimeType(e.getMimeType())
                .fileSizeBytes(e.getFileSizeBytes())
                .createdAt(e.getCreatedAt())
                .build();
    }

    private com.yoevent.auth_service.infrastructure.persistence.entity.MediaAsset toEntity(MediaAsset d) {
        return com.yoevent.auth_service.infrastructure.persistence.entity.MediaAsset.builder()
                .assetId(d.getAssetId())
                .tenantId(d.getTenantId())
                .ownerType(d.getOwnerType())
                .ownerId(d.getOwnerId())
                .assetType(d.getAssetType())
                .url(d.getUrl())
                .publicId(d.getPublicId())
                .mimeType(d.getMimeType())
                .fileSizeBytes(d.getFileSizeBytes())
                .createdAt(d.getCreatedAt())
                .build();
    }
}
