package com.yoevent.auth_service.mapper;

import com.yoevent.auth_service.dto.RolePermissionRequest;
import com.yoevent.auth_service.dto.RolePermissionResponse;
import com.yoevent.auth_service.entity.RolePermission;

public class RolePermissionMapper {

    public static RolePermissionResponse toDto(RolePermission entity) {
        if (entity == null) return null;
        RolePermissionResponse dto = new RolePermissionResponse();
        dto.setId(entity.getId());
        dto.setRoleId(entity.getRole() != null ? entity.getRole().getRoleId() : null);
        dto.setPermissionId(entity.getPermission() != null ? entity.getPermission().getPermissionId() : null);
        return dto;
    }

    public static RolePermission toEntity(RolePermissionRequest request) {
        if (request == null) return null;
        RolePermission entity = new RolePermission();
        if (request.getRoleId() != null) {
            com.yoevent.auth_service.entity.Role related = new com.yoevent.auth_service.entity.Role();
            related.setRoleId(request.getRoleId());
            entity.setRole(related);
        }
        if (request.getPermissionId() != null) {
            com.yoevent.auth_service.entity.Permission related = new com.yoevent.auth_service.entity.Permission();
            related.setPermissionId(request.getPermissionId());
            entity.setPermission(related);
        }
        return entity;
    }
}
