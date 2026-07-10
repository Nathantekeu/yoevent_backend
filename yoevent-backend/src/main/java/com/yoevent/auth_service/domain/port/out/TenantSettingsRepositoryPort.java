package com.yoevent.auth_service.domain.port.out;

import com.yoevent.auth_service.domain.model.TenantSettings;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface TenantSettingsRepositoryPort {
    Optional<TenantSettings> findById(UUID id);
    Optional<TenantSettings> findByCustomDomain(String customDomain);
    Optional<TenantSettings> findByTenantId(UUID tenantId);
    boolean existsById(UUID id);
    TenantSettings save(TenantSettings settings);
    void deleteById(UUID id);
    List<TenantSettings> findAll();
}
