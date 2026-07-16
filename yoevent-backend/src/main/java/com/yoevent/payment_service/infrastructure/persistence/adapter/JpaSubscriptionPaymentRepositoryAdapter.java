package com.yoevent.payment_service.infrastructure.persistence.adapter;

import com.yoevent.payment_service.domain.model.SubscriptionPayment;
import com.yoevent.payment_service.domain.port.out.SubscriptionPaymentRepositoryPort;
import com.yoevent.payment_service.infrastructure.persistence.repository.SubscriptionPaymentRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;

@Component
@RequiredArgsConstructor
public class JpaSubscriptionPaymentRepositoryAdapter implements SubscriptionPaymentRepositoryPort {

    private final SubscriptionPaymentRepository repository;

    @Override
    public Optional<SubscriptionPayment> findById(UUID id) {
        return repository.findById(id).map(this::toDomain);
    }

    @Override
    public List<SubscriptionPayment> findAll() {
        return repository.findAll().stream().map(this::toDomain).collect(Collectors.toList());
    }

    @Override
    public SubscriptionPayment save(SubscriptionPayment subscriptionPayment) {
        return toDomain(repository.save(toEntity(subscriptionPayment)));
    }

    @Override
    public void deleteById(UUID id) {
        repository.deleteById(id);
    }

    @Override
    public boolean existsById(UUID id) {
        return repository.existsById(id);
    }

    @Override
    public List<SubscriptionPayment> findByTenantId(UUID tenantId) {
        return repository.findByTenantId(tenantId).stream().map(this::toDomain).collect(Collectors.toList());
    }

    @Override
    public Optional<SubscriptionPayment> findByStripeSubscriptionId(String stripeSubscriptionId) {
        return repository.findByStripeSubscriptionId(stripeSubscriptionId).map(this::toDomain);
    }

    @Override
    public List<SubscriptionPayment> findByStatusAndCurrentPeriodEndBefore(String status, LocalDateTime now) {
        return repository.findByStatusAndCurrentPeriodEndBefore(status, now).stream()
                .map(this::toDomain).collect(Collectors.toList());
    }

    @Override
    public List<SubscriptionPayment> findByStatus(String status) {
        return repository.findByStatus(status).stream().map(this::toDomain).collect(Collectors.toList());
    }

    @Override
    public Optional<SubscriptionPayment> findByProviderReference(String providerReference) {
        return repository.findByProviderReference(providerReference).map(this::toDomain);
    }

    private SubscriptionPayment toDomain(com.yoevent.payment_service.infrastructure.persistence.entity.SubscriptionPayment e) {
        return SubscriptionPayment.builder()
                .id(e.getId())
                .tenantId(e.getTenantId())
                .planId(e.getPlanId())
                .amount(e.getAmount())
                .currency(e.getCurrency())
                .provider(e.getProvider())
                .stripeCustomerId(e.getStripeCustomerId())
                .stripeSubscriptionId(e.getStripeSubscriptionId())
                .status(e.getStatus())
                .providerReference(e.getProviderReference())
                .currentPeriodStart(e.getCurrentPeriodStart())
                .currentPeriodEnd(e.getCurrentPeriodEnd())
                .createdAt(e.getCreatedAt())
                .build();
    }

    private com.yoevent.payment_service.infrastructure.persistence.entity.SubscriptionPayment toEntity(SubscriptionPayment d) {
        return com.yoevent.payment_service.infrastructure.persistence.entity.SubscriptionPayment.builder()
                .id(d.getId())
                .tenantId(d.getTenantId())
                .planId(d.getPlanId())
                .amount(d.getAmount())
                .currency(d.getCurrency())
                .provider(d.getProvider())
                .stripeCustomerId(d.getStripeCustomerId())
                .stripeSubscriptionId(d.getStripeSubscriptionId())
                .status(d.getStatus())
                .providerReference(d.getProviderReference())
                .currentPeriodStart(d.getCurrentPeriodStart())
                .currentPeriodEnd(d.getCurrentPeriodEnd())
                .createdAt(d.getCreatedAt())
                .build();
    }
}
