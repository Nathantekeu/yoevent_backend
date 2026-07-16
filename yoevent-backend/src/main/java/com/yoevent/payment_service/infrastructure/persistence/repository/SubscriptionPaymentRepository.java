package com.yoevent.payment_service.infrastructure.persistence.repository;

import com.yoevent.payment_service.infrastructure.persistence.entity.SubscriptionPayment;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;
import java.util.UUID;



@Repository
public interface SubscriptionPaymentRepository extends JpaRepository<SubscriptionPayment, UUID> {
    List<SubscriptionPayment> findByTenantId(UUID tenantId);
    Optional<SubscriptionPayment> findByStripeSubscriptionId(String stripeSubscriptionId);
    List<SubscriptionPayment> findByStatusAndCurrentPeriodEndBefore(String status, java.time.LocalDateTime now);
    List<SubscriptionPayment> findByStatus(String status);
    Optional<SubscriptionPayment> findByProviderReference(String providerReference);
}