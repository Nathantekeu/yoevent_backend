package com.yoevent.ticketing_service.domain.port.out;

import java.math.BigDecimal;
import java.util.UUID;

public interface AuthServicePort {

    CommissionSettings getCommissionSettings();

    TenantLimits getTenantLimits(UUID tenantId);

    record CommissionSettings(BigDecimal baseCommissionRate, BigDecimal premiumCommissionFlatFee) {}

    record TenantLimits(String planName, Integer maxEvents, Integer maxUsers, Integer maxAttendeesPerEvent) {}
}
