package com.yoevent.auth_service.infrastructure.persistence.repository;

import com.yoevent.auth_service.infrastructure.persistence.entity.TenantApiKey;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface TenantApiKeyRepository extends JpaRepository<TenantApiKey, UUID> {
    List<TenantApiKey> findByTenantIdAndRevokedFalse(UUID tenantId);
    List<TenantApiKey> findByTenantId(UUID tenantId);
    Optional<TenantApiKey> findByKeyHash(String keyHash);
}
