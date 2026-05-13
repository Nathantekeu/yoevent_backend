package com.yoevent.auth_service.mapper;

import com.yoevent.auth_service.dto.RoleRequest;
import com.yoevent.auth_service.dto.RoleResponse;
import com.yoevent.auth_service.entity.Role;

public class RoleMapper {

    public static RoleResponse toDto(Role entity) {
        if (entity == null) return null;
        RoleResponse dto = new RoleResponse();
        dto.setRoleId(entity.getRoleId());
        dto.setTenantId(entity.getTenant() != null ? entity.getTenant().getTenantId() : null);
        dto.setName(entity.getName());
        dto.setDescription(entity.getDescription());
        dto.setLevel(entity.getLevel());
        return dto;
    }

    public static Role toEntity(RoleRequest request) {
        if (request == null) return null;
        Role entity = new Role();
        if (request.getTenantId() != null) {
            com.yoevent.auth_service.entity.Tenant related = new com.yoevent.auth_service.entity.Tenant();
            related.setTenantId(request.getTenantId());
            entity.setTenant(related);
        }
        entity.setName(request.getName());
        entity.setDescription(request.getDescription());
        entity.setLevel(request.getLevel());
        return entity;
    }
}
