package com.yoevent.event_service.domain.port.out;

import java.util.UUID;

public interface AuthServicePort {

    TenantLimits getTenantLimits(UUID tenantId);

    record TenantLimits(String planName, Integer maxEvents, Integer maxUsers, Integer maxAttendeesPerEvent) {}
}
