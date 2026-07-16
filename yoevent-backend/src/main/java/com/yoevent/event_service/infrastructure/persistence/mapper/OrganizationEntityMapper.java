package com.yoevent.event_service.infrastructure.persistence.mapper;

import com.yoevent.event_service.domain.model.Organization;

public final class OrganizationEntityMapper {

    private OrganizationEntityMapper() {}

    public static Organization toDomain(com.yoevent.event_service.infrastructure.persistence.entity.Organization entity) {
        if (entity == null) return null;
        return Organization.builder()
                .tenantId(entity.getTenantId())
                .id(entity.getId())
                .name(entity.getName())
                .type(entity.getType())
                .website(entity.getWebsite())
                .logo(entity.getLogo())
                .createdAt(entity.getCreatedAt())
                .build();
    }

    public static com.yoevent.event_service.infrastructure.persistence.entity.Organization toEntity(Organization domain) {
        if (domain == null) return null;
        return com.yoevent.event_service.infrastructure.persistence.entity.Organization.builder()
                .tenantId(domain.getTenantId())
                .id(domain.getId())
                .name(domain.getName())
                .type(domain.getType())
                .website(domain.getWebsite())
                .logo(domain.getLogo())
                .createdAt(domain.getCreatedAt())
                .build();
    }
}
