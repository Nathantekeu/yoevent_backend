package com.yoevent.auth_service.mapper;

import com.yoevent.auth_service.dto.PermissionRequest;
import com.yoevent.auth_service.dto.PermissionResponse;
import com.yoevent.auth_service.entity.Permission;

public class PermissionMapper {

    public static PermissionResponse toDto(Permission entity) {
        if (entity == null) return null;
        PermissionResponse dto = new PermissionResponse();
        dto.setPermissionId(entity.getPermissionId());
        dto.setName(entity.getName());
        dto.setDescription(entity.getDescription());
        dto.setModule(entity.getModule());
        return dto;
    }

    public static Permission toEntity(PermissionRequest request) {
        if (request == null) return null;
        Permission entity = new Permission();
        entity.setName(request.getName());
        entity.setDescription(request.getDescription());
        entity.setModule(request.getModule());
        return entity;
    }
}
