package com.yoevent.auth_service.infrastructure.web.mapper;

import com.yoevent.auth_service.domain.model.Permission;
import com.yoevent.auth_service.infrastructure.web.dto.PermissionRequest;
import com.yoevent.auth_service.infrastructure.web.dto.PermissionResponse;


public class PermissionMapper {

    public static PermissionResponse toResponse(Permission domain) {
        if (domain == null) return null;
        return PermissionResponse.builder()
                .permissionId(domain.getPermissionId())
                .name(domain.getName())
                .description(domain.getDescription())
                .module(domain.getModule())
                .build();
    }

    public static Permission toDomain(PermissionRequest request) {
        if (request == null) return null;
        return Permission.builder()
                .name(request.getName())
                .description(request.getDescription())
                .module(request.getModule())
                .build();
    }
}
