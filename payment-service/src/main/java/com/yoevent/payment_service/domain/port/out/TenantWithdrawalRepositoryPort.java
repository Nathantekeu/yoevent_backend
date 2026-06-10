package com.yoevent.payment_service.domain.port.out;

import com.yoevent.payment_service.domain.model.TenantWithdrawal;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface TenantWithdrawalRepositoryPort {

    Optional<TenantWithdrawal> findById(UUID id);

    List<TenantWithdrawal> findAll();

    TenantWithdrawal save(TenantWithdrawal withdrawal);

    void deleteById(UUID id);

    boolean existsById(UUID id);

    List<TenantWithdrawal> findByTenantId(UUID tenantId);

    List<TenantWithdrawal> findByTenantIdAndStatus(UUID tenantId, String status);
}
