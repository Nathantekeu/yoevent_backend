package com.yoevent.payment_service.domain.port.in;

import com.yoevent.payment_service.domain.model.TenantWithdrawal;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

public interface TenantWithdrawalUseCase {

    List<TenantWithdrawal> getWithdrawalsByTenantId(UUID tenantId);

    BigDecimal getAvailableBalance(UUID tenantId);

    TenantWithdrawal withdraw(UUID tenantId, BigDecimal amount, String currency, String provider);

    void deleteById(UUID id);
}
