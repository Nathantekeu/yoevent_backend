package com.yoevent.auth_service.application.service;

import com.yoevent.auth_service.domain.model.Tenant;
import com.yoevent.auth_service.domain.model.SubscriptionPlan;
import com.yoevent.auth_service.domain.port.out.SubscriptionPlanRepositoryPort;
import com.yoevent.auth_service.domain.port.out.TenantRepositoryPort;
import com.yoevent.auth_service.infrastructure.exception.ResourceNotFoundException;
import com.yoevent.auth_service.infrastructure.web.dto.TenantLimitsResponse;
import com.yoevent.common.tenant.PlanFeature;
import com.yoevent.events.TenantPlanChangedEvent;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;

import java.util.Arrays;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class PlanLimitService {

    private final TenantRepositoryPort tenantRepository;
    private final SubscriptionPlanRepositoryPort planRepository;
    private final ApplicationEventPublisher applicationEventPublisher;

    public TenantLimitsResponse getLimitsForTenant(UUID tenantId) {
        Tenant tenant = tenantRepository.findById(tenantId)
                .orElseThrow(() -> new ResourceNotFoundException("Tenant not found: " + tenantId));

        SubscriptionPlan plan = null;
        if (tenant.getSubscriptionPlanId() != null) {
            plan = planRepository.findById(tenant.getSubscriptionPlanId()).orElse(null);
        }
        if (plan == null) {
            plan = planRepository.findByName("FREE").orElse(null);
        }

        Set<String> features = Set.of();
        if (plan != null && plan.getFeaturesEnabled() != null) {
            features = Arrays.stream(PlanFeature.parseNames(plan.getFeaturesEnabled()))
                    .collect(Collectors.toSet());
        }

        return TenantLimitsResponse.builder()
                .tenantId(tenantId)
                .planName(plan != null ? plan.getName() : "FREE")
                .maxEvents(plan != null ? plan.getMaxEvents() : 3)
                .maxUsers(plan != null ? plan.getMaxUsers() : 1)
                .maxAttendeesPerEvent(plan != null ? plan.getMaxAttendeesPerEvent() : 100)
                .featuresEnabled(features)
                .build();
    }

    public void publishPlanChanged(UUID tenantId) {
        TenantLimitsResponse limits = getLimitsForTenant(tenantId);
        TenantPlanChangedEvent event = TenantPlanChangedEvent.builder()
                .tenantId(tenantId.toString())
                .planName(limits.getPlanName())
                .maxEvents(limits.getMaxEvents())
                .maxUsers(limits.getMaxUsers())
                .maxAttendeesPerEvent(limits.getMaxAttendeesPerEvent())
                .build();
        try {
            // In monolith: publish in-process instead of Kafka
            applicationEventPublisher.publishEvent(event);
        } catch (Exception e) {
            log.error("Failed to publish plan changed event for tenant {}", tenantId, e);
        }
    }
}
