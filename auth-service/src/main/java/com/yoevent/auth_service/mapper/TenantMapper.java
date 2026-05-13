package com.yoevent.auth_service.mapper;

import com.yoevent.auth_service.dto.TenantRequest;
import com.yoevent.auth_service.dto.TenantResponse;
import com.yoevent.auth_service.entity.Tenant;

public class TenantMapper {

    public static TenantResponse toDto(Tenant entity) {
        if (entity == null) return null;
        TenantResponse dto = new TenantResponse();
        dto.setTenantId(entity.getTenantId());
        dto.setPlatformId(entity.getPlatform() != null ? entity.getPlatform().getUuid() : null);
        dto.setPlanId(entity.getSubscriptionPlan() != null ? entity.getSubscriptionPlan().getPlanId() : null);
        dto.setName(entity.getName());
        dto.setSlug(entity.getSlug());
        dto.setLogo(entity.getLogo());
        dto.setIndustryType(entity.getIndustryType());
        dto.setStatus(entity.getStatus());
        dto.setCreatedAt(entity.getCreatedAt());
        return dto;
    }

    public static Tenant toEntity(TenantRequest request) {
        if (request == null) return null;
        Tenant entity = new Tenant();
        if (request.getPlatformId() != null) {
            com.yoevent.auth_service.entity.Platform related = new com.yoevent.auth_service.entity.Platform();
            related.setUuid(request.getPlatformId());
            entity.setPlatform(related);
        }
        if (request.getPlanId() != null) {
            com.yoevent.auth_service.entity.SubscriptionPlan related = new com.yoevent.auth_service.entity.SubscriptionPlan();
            related.setPlanId(request.getPlanId());
            entity.setSubscriptionPlan(related);
        }
        entity.setName(request.getName());
        entity.setSlug(request.getSlug());
        entity.setLogo(request.getLogo());
        entity.setIndustryType(request.getIndustryType());
        entity.setStatus(request.getStatus());
        return entity;
    }
}
