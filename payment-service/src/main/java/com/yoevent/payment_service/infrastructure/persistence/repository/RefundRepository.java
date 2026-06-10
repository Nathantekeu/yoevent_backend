package com.yoevent.payment_service.infrastructure.persistence.repository;

import com.yoevent.payment_service.infrastructure.persistence.entity.Refund;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.UUID;


@Repository
public interface RefundRepository extends JpaRepository<Refund, UUID> {
    java.util.List<Refund> findByTenantIdAndStatus(UUID tenantId, String status);
}