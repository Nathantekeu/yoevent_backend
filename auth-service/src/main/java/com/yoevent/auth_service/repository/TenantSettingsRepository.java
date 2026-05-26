package com.yoevent.auth_service.repository;

import com.yoevent.auth_service.entity.TenantSettings;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.UUID;

@Repository
public interface TenantSettingsRepository extends JpaRepository<TenantSettings, UUID> {
    java.util.Optional<TenantSettings> findByCustomDomain(String customDomain);
}
