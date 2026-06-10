package com.yoevent.payment_service.domain.port.out;

import java.util.Map;
import java.util.Optional;
import java.util.UUID;

public interface AuthServicePort {

    Optional<TenantInfo> getTenant(UUID tenantId);

    Optional<Map<String, Object>> getTenantSettings(UUID tenantId);

    void upgradeTenantPlan(UUID tenantId, UUID planId);

    void downgradeTenantToFree(UUID tenantId);

    record TenantInfo(String stripeAccountId, boolean stripeOnboardingComplete) {}
}
