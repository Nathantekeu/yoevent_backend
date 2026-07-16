package com.yoevent.payment_service.domain.port.out;

import com.yoevent.payment_service.domain.model.SubscriptionPayment;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface SubscriptionPaymentRepositoryPort {

    Optional<SubscriptionPayment> findById(UUID id);

    List<SubscriptionPayment> findAll();

    SubscriptionPayment save(SubscriptionPayment subscriptionPayment);

    void deleteById(UUID id);

    boolean existsById(UUID id);

    List<SubscriptionPayment> findByTenantId(UUID tenantId);

    Optional<SubscriptionPayment> findByStripeSubscriptionId(String stripeSubscriptionId);

    List<SubscriptionPayment> findByStatusAndCurrentPeriodEndBefore(String status, LocalDateTime now);

    List<SubscriptionPayment> findByStatus(String status);

    Optional<SubscriptionPayment> findByProviderReference(String providerReference);
}
