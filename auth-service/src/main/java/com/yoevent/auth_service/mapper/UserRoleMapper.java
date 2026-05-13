package com.yoevent.auth_service.mapper;

import com.yoevent.auth_service.dto.UserRoleRequest;
import com.yoevent.auth_service.dto.UserRoleResponse;
import com.yoevent.auth_service.entity.UserRole;

public class UserRoleMapper {

    public static UserRoleResponse toDto(UserRole entity) {
        if (entity == null) return null;
        UserRoleResponse dto = new UserRoleResponse();
        dto.setId(entity.getId());
        dto.setUserId(entity.getUser() != null ? entity.getUser().getUserId() : null);
        dto.setRoleId(entity.getRole() != null ? entity.getRole().getRoleId() : null);
        dto.setEventId(entity.getEventId());
        dto.setAssignedAt(entity.getAssignedAt());
        dto.setAssignedBy(entity.getAssignedBy());
        return dto;
    }

    public static UserRole toEntity(UserRoleRequest request) {
        if (request == null) return null;
        UserRole entity = new UserRole();
        if (request.getUserId() != null) {
            com.yoevent.auth_service.entity.User related = new com.yoevent.auth_service.entity.User();
            related.setUserId(request.getUserId());
            entity.setUser(related);
        }
        if (request.getRoleId() != null) {
            com.yoevent.auth_service.entity.Role related = new com.yoevent.auth_service.entity.Role();
            related.setRoleId(request.getRoleId());
            entity.setRole(related);
        }
        entity.setEventId(request.getEventId());
        entity.setAssignedAt(request.getAssignedAt());
        entity.setAssignedBy(request.getAssignedBy());
        return entity;
    }
}
