package com.yoevent.auth_service.infrastructure.web.mapper;

import com.yoevent.auth_service.domain.model.UserRole;
import com.yoevent.auth_service.infrastructure.web.dto.UserRoleRequest;
import com.yoevent.auth_service.infrastructure.web.dto.UserRoleResponse;


public class UserRoleMapper {

    public static UserRoleResponse toResponse(UserRole domain) {
        if (domain == null) return null;
        return UserRoleResponse.builder()
                .id(domain.getId())
                .userId(domain.getUserId())
                .roleId(domain.getRoleId())
                .eventId(domain.getEventId())
                .assignedAt(domain.getAssignedAt())
                .assignedBy(domain.getAssignedBy())
                .build();
    }

    public static UserRole toDomain(UserRoleRequest request) {
        if (request == null) return null;
        return UserRole.builder()
                .userId(request.getUserId())
                .roleId(request.getRoleId())
                .eventId(request.getEventId())
                .assignedAt(request.getAssignedAt())
                .assignedBy(request.getAssignedBy())
                .build();
    }
}
