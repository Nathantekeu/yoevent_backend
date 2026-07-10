package com.yoevent.auth_service.domain.port.in;

import com.yoevent.auth_service.domain.model.TenantSettings;
import java.util.List;
import java.util.UUID;

public interface TenantSettingsUseCase {
    List<TenantSettings> findAll();
    TenantSettings findById(UUID id);
    TenantSettings findByCustomDomain(String domain);
    TenantSettings findByTenantId(UUID tenantId);
    TenantSettings save(TenantSettings settings);
    TenantSettings update(UUID id, TenantSettings settings);
    void deleteById(UUID id);
}
