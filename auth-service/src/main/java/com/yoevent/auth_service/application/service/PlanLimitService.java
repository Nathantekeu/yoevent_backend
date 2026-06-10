package com.yoevent.auth_service.application.service;

import com.yoevent.auth_service.domain.model.Tenant;
import com.yoevent.auth_service.domain.model.SubscriptionPlan;
import com.yoevent.auth_service.domain.port.out.SubscriptionPlanRepositoryPort;
import com.yoevent.auth_service.domain.port.out.TenantRepositoryPort;
import com.yoevent.auth_service.infrastructure.exception.ResourceNotFoundException;
import com.yoevent.auth_service.infrastructure.web.dto.TenantLimitsResponse;
import com.yoevent.events.EventJsonMapper;
import com.yoevent.events.KafkaTopics;
import com.yoevent.events.TenantPlanChangedEvent;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
public class PlanLimitService {

    private final TenantRepositoryPort tenantRepository;
    private final SubscriptionPlanRepositoryPort planRepository;
    private final KafkaTemplate<String, Object> kafkaTemplate;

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

        return TenantLimitsResponse.builder()
                .tenantId(tenantId)
                .planName(plan != null ? plan.getName() : "FREE")
                .maxEvents(plan != null ? plan.getMaxEvents() : 3)
                .maxUsers(plan != null ? plan.getMaxUsers() : 1)
                .maxAttendeesPerEvent(plan != null ? plan.getMaxAttendeesPerEvent() : 100)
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
            kafkaTemplate.send(KafkaTopics.TENANT_PLAN_CHANGED, tenantId.toString(),
                    EventJsonMapper.toJson(event));
        } catch (Exception e) {
            log.error("Failed to publish plan changed event for tenant {}", tenantId, e);
        }
    }
}
