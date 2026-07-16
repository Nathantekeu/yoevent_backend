package com.yoevent.event_service.infrastructure.web.mapper;

import com.yoevent.event_service.infrastructure.persistence.entity.Role;
import com.yoevent.event_service.infrastructure.web.dto.RoleRequest;
import com.yoevent.event_service.infrastructure.web.dto.RoleResponse;

public class RoleMapper {

    public static RoleResponse toDto(Role entity) {
        if (entity == null) return null;
        RoleResponse dto = new RoleResponse();
        dto.setId(entity.getId());
        dto.setTenantId(entity.getTenantId());
        dto.setName(entity.getName());
        dto.setCategory(entity.getCategory());
        dto.setDescription(entity.getDescription());
        return dto;
    }

    public static Role toEntity(RoleRequest request) {
        if (request == null) return null;
        Role entity = new Role();
        entity.setTenantId(request.getTenantId());
        entity.setName(request.getName());
        entity.setCategory(request.getCategory());
        entity.setDescription(request.getDescription());
        return entity;
    }
}
