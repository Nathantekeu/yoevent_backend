package com.yoevent.auth_service.domain.port.out;

import com.yoevent.auth_service.domain.model.MediaAsset;

import java.util.Optional;
import java.util.UUID;

public interface MediaRepositoryPort {
    MediaAsset save(MediaAsset asset);
    Optional<MediaAsset> findById(UUID id);
    void deleteByTenantId(UUID tenantId);
}
