package com.yoevent.auth_service.mapper;

import com.yoevent.auth_service.dto.SubscriptionPlanRequest;
import com.yoevent.auth_service.dto.SubscriptionPlanResponse;
import com.yoevent.auth_service.entity.SubscriptionPlan;

public class SubscriptionPlanMapper {

    public static SubscriptionPlanResponse toDto(SubscriptionPlan entity) {
        if (entity == null) return null;
        SubscriptionPlanResponse dto = new SubscriptionPlanResponse();
        dto.setPlanId(entity.getPlanId());
        dto.setName(entity.getName());
        dto.setPrice(entity.getPrice());
        dto.setBillingCycle(entity.getBillingCycle());
        dto.setMaxEvents(entity.getMaxEvents());
        dto.setMaxUsers(entity.getMaxUsers());
        dto.setMaxAttendeesPerEvent(entity.getMaxAttendeesPerEvent());
        dto.setFeaturesEnabled(entity.getFeaturesEnabled());
        dto.setCreatedAt(entity.getCreatedAt());
        return dto;
    }

    public static SubscriptionPlan toEntity(SubscriptionPlanRequest request) {
        if (request == null) return null;
        SubscriptionPlan entity = new SubscriptionPlan();
        entity.setName(request.getName());
        entity.setPrice(request.getPrice());
        entity.setBillingCycle(request.getBillingCycle());
        entity.setMaxEvents(request.getMaxEvents());
        entity.setMaxUsers(request.getMaxUsers());
        entity.setMaxAttendeesPerEvent(request.getMaxAttendeesPerEvent());
        entity.setFeaturesEnabled(request.getFeaturesEnabled());
        return entity;
    }
}
