package com.yoevent.payment_service.domain.port.out;

import com.yoevent.payment_service.domain.model.Payment;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Output port (SPI) for Payment persistence.
 * Implemented by the infrastructure adapter (PaymentRepositoryAdapter).
 */
public interface PaymentRepositoryPort {

    Optional<Payment> findById(UUID id);

    List<Payment> findAll();

    Payment save(Payment entity);

    void deleteById(UUID id);

    boolean existsById(UUID id);

    Optional<Payment> findByProviderReference(String providerReference);

    List<Payment> findByOrderId(UUID orderId);

    List<Payment> findByTenantId(UUID tenantId);
}
