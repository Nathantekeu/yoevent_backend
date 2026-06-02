package com.yoevent.payment_service.domain.port.out;

import com.yoevent.payment_service.domain.model.SubscriptionPayment;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Output port (SPI) for SubscriptionPayment persistence.
 * Implemented by the infrastructure adapter (SubscriptionPaymentRepositoryAdapter).
 */
public interface SubscriptionPaymentRepositoryPort {

    Optional<SubscriptionPayment> findById(UUID id);

    List<SubscriptionPayment> findAll();

    SubscriptionPayment save(SubscriptionPayment entity);

    void deleteById(UUID id);

    boolean existsById(UUID id);

    List<SubscriptionPayment> findByTenantId(UUID tenantId);

    Optional<SubscriptionPayment> findByStripeSubscriptionId(String stripeSubscriptionId);
}
