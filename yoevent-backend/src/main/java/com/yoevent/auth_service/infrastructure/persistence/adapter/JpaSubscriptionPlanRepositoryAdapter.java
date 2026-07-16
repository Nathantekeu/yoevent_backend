package com.yoevent.auth_service.infrastructure.persistence.adapter;

import com.yoevent.auth_service.domain.model.SubscriptionPlan;
import com.yoevent.auth_service.domain.port.out.SubscriptionPlanRepositoryPort;
import com.yoevent.auth_service.infrastructure.persistence.repository.SubscriptionPlanRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;

@Component
@RequiredArgsConstructor
public class JpaSubscriptionPlanRepositoryAdapter implements SubscriptionPlanRepositoryPort {

    private final SubscriptionPlanRepository repository;

    @Override
    public Optional<SubscriptionPlan> findById(UUID id) {
        return repository.findById(id).map(this::toDomain);
    }

    @Override
    public Optional<SubscriptionPlan> findByName(String name) {
        return repository.findFirstByName(name).map(this::toDomain);
    }

    @Override
    public boolean existsById(UUID id) {
        return repository.existsById(id);
    }

    @Override
    public SubscriptionPlan save(SubscriptionPlan plan) {
        return toDomain(repository.save(toEntity(plan)));
    }

    @Override
    public void deleteById(UUID id) {
        repository.deleteById(id);
    }

    @Override
    public List<SubscriptionPlan> findAll() {
        return repository.findAll().stream().map(this::toDomain).collect(Collectors.toList());
    }

    private SubscriptionPlan toDomain(com.yoevent.auth_service.infrastructure.persistence.entity.SubscriptionPlan e) {
        return SubscriptionPlan.builder()
                .planId(e.getPlanId())
                .tenantId(e.getTenantId())
                .name(e.getName())
                .price(e.getPrice())
                .billingCycle(e.getBillingCycle())
                .maxEvents(e.getMaxEvents())
                .maxUsers(e.getMaxUsers())
                .maxAttendeesPerEvent(e.getMaxAttendeesPerEvent())
                .featuresEnabled(e.getFeaturesEnabled())
                .createdAt(e.getCreatedAt())
                .description(e.getDescription())
                .currency(e.getCurrency())
                .status(e.getStatus())
                .build();
    }

    private com.yoevent.auth_service.infrastructure.persistence.entity.SubscriptionPlan toEntity(SubscriptionPlan d) {
        return com.yoevent.auth_service.infrastructure.persistence.entity.SubscriptionPlan.builder()
                .planId(d.getPlanId())
                .tenantId(d.getTenantId())
                .name(d.getName())
                .price(d.getPrice())
                .billingCycle(d.getBillingCycle())
                .maxEvents(d.getMaxEvents())
                .maxUsers(d.getMaxUsers())
                .maxAttendeesPerEvent(d.getMaxAttendeesPerEvent())
                .featuresEnabled(d.getFeaturesEnabled())
                .createdAt(d.getCreatedAt())
                .description(d.getDescription())
                .currency(d.getCurrency())
                .status(d.getStatus())
                .build();
    }
}
