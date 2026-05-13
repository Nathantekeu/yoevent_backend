package com.yoevent.auth_service.mapper;

import com.yoevent.auth_service.dto.UserRequest;
import com.yoevent.auth_service.dto.UserResponse;
import com.yoevent.auth_service.entity.User;

public class UserMapper {

    public static UserResponse toDto(User entity) {
        if (entity == null) return null;
        UserResponse dto = new UserResponse();
        dto.setUserId(entity.getUserId());
        dto.setTenantId(entity.getTenant() != null ? entity.getTenant().getTenantId() : null);
        dto.setFirstName(entity.getFirstName());
        dto.setLastName(entity.getLastName());
        dto.setEmail(entity.getEmail());
        dto.setPhone(entity.getPhone());
        dto.setPasswordHash(entity.getPasswordHash());
        dto.setAvatar(entity.getAvatar());
        dto.setStatus(entity.getStatus());
        dto.setEmailVerified(entity.getEmailVerified());
        dto.setCreatedAt(entity.getCreatedAt());
        dto.setLastLogin(entity.getLastLogin());
        return dto;
    }

    public static User toEntity(UserRequest request) {
        if (request == null) return null;
        User entity = new User();
        if (request.getTenantId() != null) {
            com.yoevent.auth_service.entity.Tenant related = new com.yoevent.auth_service.entity.Tenant();
            related.setTenantId(request.getTenantId());
            entity.setTenant(related);
        }
        entity.setFirstName(request.getFirstName());
        entity.setLastName(request.getLastName());
        entity.setEmail(request.getEmail());
        entity.setPhone(request.getPhone());
        entity.setPasswordHash(request.getPasswordHash());
        entity.setAvatar(request.getAvatar());
        entity.setStatus(request.getStatus());
        entity.setEmailVerified(request.getEmailVerified());
        entity.setLastLogin(request.getLastLogin());
        return entity;
    }
}
