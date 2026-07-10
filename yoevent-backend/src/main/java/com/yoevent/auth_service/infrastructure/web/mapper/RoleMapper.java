package com.yoevent.auth_service.infrastructure.web.mapper;

import com.yoevent.auth_service.domain.model.Role;
import com.yoevent.auth_service.infrastructure.web.dto.RoleRequest;
import com.yoevent.auth_service.infrastructure.web.dto.RoleResponse;


public class RoleMapper {

    public static RoleResponse toResponse(Role domain) {
        if (domain == null) return null;
        return RoleResponse.builder()
                .roleId(domain.getRoleId())
                .tenantId(domain.getTenantId())
                .name(domain.getName())
                .description(domain.getDescription())
                .level(domain.getLevel())
                .build();
    }

    public static Role toDomain(RoleRequest request) {
        if (request == null) return null;
        return Role.builder()
                .tenantId(request.getTenantId())
                .name(request.getName())
                .description(request.getDescription())
                .level(request.getLevel())
                .build();
    }
}
