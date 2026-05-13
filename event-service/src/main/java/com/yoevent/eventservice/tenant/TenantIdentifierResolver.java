package com.yoevent.eventservice.tenant;

import org.hibernate.context.spi.CurrentTenantIdentifierResolver;
import org.springframework.stereotype.Component;

@Component
public class TenantIdentifierResolver implements CurrentTenantIdentifierResolver<String> {

    @Override
    public String resolveCurrentTenantIdentifier() {
        String tenantId = TenantContext.getTenantId();
        return tenantId != null ? tenantId : "DEFAULT"; // Fallback or global schema
    }

    @Override
    public boolean validateExistingCurrentSessions() {
        return true;
    }
}
