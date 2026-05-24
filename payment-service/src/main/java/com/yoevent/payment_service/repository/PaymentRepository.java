package com.yoevent.payment_service.repository;

import com.yoevent.payment_service.entity.Payment;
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
}
