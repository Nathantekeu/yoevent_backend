package com.yoevent.auth_service.infrastructure.web.mapper;

import com.yoevent.auth_service.domain.model.RolePermission;
import com.yoevent.auth_service.infrastructure.web.dto.RolePermissionRequest;
import com.yoevent.auth_service.infrastructure.web.dto.RolePermissionResponse;


public class RolePermissionMapper {

    public static RolePermissionResponse toResponse(RolePermission domain) {
        if (domain == null) return null;
        return RolePermissionResponse.builder()
                .id(domain.getId())
                .roleId(domain.getRoleId())
                .permissionId(domain.getPermissionId())
                .build();
    }

    public static RolePermission toDomain(RolePermissionRequest request) {
        if (request == null) return null;
        return RolePermission.builder()
                .roleId(request.getRoleId())
                .permissionId(request.getPermissionId())
                .build();
    }
}
