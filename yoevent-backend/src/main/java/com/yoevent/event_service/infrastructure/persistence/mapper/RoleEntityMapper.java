package com.yoevent.event_service.infrastructure.persistence.mapper;

import com.yoevent.event_service.domain.model.Role;

public final class RoleEntityMapper {

    private RoleEntityMapper() {}

    public static Role toDomain(com.yoevent.event_service.infrastructure.persistence.entity.Role entity) {
        if (entity == null) return null;
        return Role.builder()
                .tenantId(entity.getTenantId())
                .id(entity.getId())
                .name(entity.getName())
                .category(entity.getCategory())
                .description(entity.getDescription())
                .build();
    }

    public static com.yoevent.event_service.infrastructure.persistence.entity.Role toEntity(Role domain) {
        if (domain == null) return null;
        return com.yoevent.event_service.infrastructure.persistence.entity.Role.builder()
                .tenantId(domain.getTenantId())
                .id(domain.getId())
                .name(domain.getName())
                .category(domain.getCategory())
                .description(domain.getDescription())
                .build();
    }
}
