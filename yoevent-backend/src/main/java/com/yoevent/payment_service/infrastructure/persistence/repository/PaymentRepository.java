package com.yoevent.payment_service.infrastructure.persistence.repository;

import com.yoevent.payment_service.infrastructure.persistence.entity.Payment;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;
import java.util.UUID;


@Repository
public interface PaymentRepository extends JpaRepository<Payment, UUID> {
    Optional<Payment> findByProviderReference(String providerReference);
    List<Payment> findByOrderId(UUID orderId);
    List<Payment> findByTenantId(UUID tenantId);
    List<Payment> findByUserId(UUID userId);
    List<Payment> findByTenantIdAndStatusIn(UUID tenantId, List<String> statuses);
    List<Payment> findByStatus(String status);
}