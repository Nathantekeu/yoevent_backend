package com.yoevent.auth_service.domain.port.in;

import com.yoevent.auth_service.domain.model.Tenant;
import java.util.List;
import java.util.UUID;

public interface TenantUseCase {
    List<Tenant> findAll();
    Tenant findById(UUID id);
    Tenant findBySlug(String slug);
    Tenant save(Tenant tenant);
    Tenant update(UUID id, Tenant tenant);
    Tenant upgradeToOrganization(UUID id);
    Tenant updatePlan(UUID id, UUID planId, String planName);
    Tenant downgradeToFree(UUID id);
    void deleteById(UUID id);
}
