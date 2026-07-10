package com.yoevent.auth_service.infrastructure.persistence.repository;

import com.yoevent.auth_service.infrastructure.persistence.entity.MediaAsset;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.UUID;

@Repository
public interface MediaAssetRepository extends JpaRepository<MediaAsset, UUID> {
    void deleteByTenantId(UUID tenantId);
}
