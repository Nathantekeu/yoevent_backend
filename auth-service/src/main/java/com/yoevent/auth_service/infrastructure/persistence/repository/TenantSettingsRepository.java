package com.yoevent.auth_service.infrastructure.persistence.repository;

import com.yoevent.auth_service.infrastructure.persistence.entity.TenantSettings;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.UUID;


@Repository
public interface TenantSettingsRepository extends JpaRepository<TenantSettings, UUID> {
    java.util.Optional<TenantSettings> findByCustomDomain(String customDomain);
    java.util.Optional<TenantSettings> findByTenant_TenantId(UUID tenantId);
}