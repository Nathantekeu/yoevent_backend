package com.yoevent.payment_service.infrastructure.persistence.repository;

import com.yoevent.payment_service.infrastructure.persistence.entity.TenantWithdrawal;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.UUID;

@Repository
public interface TenantWithdrawalRepository extends JpaRepository<TenantWithdrawal, UUID> {
    List<TenantWithdrawal> findByTenantId(UUID tenantId);
    List<TenantWithdrawal> findByTenantIdAndStatus(UUID tenantId, String status);
}
