package com.yoevent.auth_service.infrastructure.web.mapper;

import com.yoevent.auth_service.domain.model.SubscriptionPlan;
import com.yoevent.auth_service.infrastructure.web.dto.SubscriptionPlanRequest;
import com.yoevent.auth_service.infrastructure.web.dto.SubscriptionPlanResponse;


public class SubscriptionPlanMapper {

    public static SubscriptionPlanResponse toResponse(SubscriptionPlan domain) {
        if (domain == null) return null;
        return SubscriptionPlanResponse.builder()
                .planId(domain.getPlanId())
                .name(domain.getName())
                .price(domain.getPrice())
                .billingCycle(domain.getBillingCycle())
                .maxEvents(domain.getMaxEvents())
                .maxUsers(domain.getMaxUsers())
                .maxAttendeesPerEvent(domain.getMaxAttendeesPerEvent())
                .featuresEnabled(domain.getFeaturesEnabled())
                .createdAt(domain.getCreatedAt())
                .description(domain.getDescription())
                .currency(domain.getCurrency())
                .status(domain.getStatus())
                .build();
    }

    public static SubscriptionPlan toDomain(SubscriptionPlanRequest request) {
        if (request == null) return null;
        return SubscriptionPlan.builder()
                .name(request.getName())
                .price(request.getPrice())
                .billingCycle(request.getBillingCycle())
                .maxEvents(request.getMaxEvents())
                .maxUsers(request.getMaxUsers())
                .maxAttendeesPerEvent(request.getMaxAttendeesPerEvent())
                .featuresEnabled(request.getFeaturesEnabled())
                .description(request.getDescription())
                .currency(request.getCurrency())
                .status(request.getStatus())
                .build();
    }
}
