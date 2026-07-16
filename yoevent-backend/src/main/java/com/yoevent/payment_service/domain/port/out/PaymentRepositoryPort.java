package com.yoevent.payment_service.domain.port.out;

import com.yoevent.payment_service.domain.model.Payment;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface PaymentRepositoryPort {

    Optional<Payment> findById(UUID id);

    List<Payment> findAll();

    Payment save(Payment payment);

    void deleteById(UUID id);

    boolean existsById(UUID id);

    Optional<Payment> findByProviderReference(String providerReference);

    List<Payment> findByOrderId(UUID orderId);

    List<Payment> findByTenantId(UUID tenantId);

    List<Payment> findByUserId(UUID userId);

    List<Payment> findByTenantIdAndStatusIn(UUID tenantId, List<String> statuses);

    List<Payment> findByStatus(String status);
}
