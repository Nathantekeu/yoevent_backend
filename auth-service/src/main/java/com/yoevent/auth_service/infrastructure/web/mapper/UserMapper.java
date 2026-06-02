package com.yoevent.auth_service.infrastructure.web.mapper;

import com.yoevent.auth_service.domain.model.User;
import com.yoevent.auth_service.infrastructure.web.dto.UserRequest;
import com.yoevent.auth_service.infrastructure.web.dto.UserResponse;


public class UserMapper {

    public static UserResponse toResponse(User domain) {
        if (domain == null) return null;
        return UserResponse.builder()
                .userId(domain.getUserId())
                .tenantId(domain.getTenantId())
                .firstName(domain.getFirstName())
                .lastName(domain.getLastName())
                .email(domain.getEmail())
                .phone(domain.getPhone())
                .passwordHash(domain.getPasswordHash())
                .avatar(domain.getAvatar())
                .status(domain.getStatus())
                .emailVerified(domain.getEmailVerified())
                .createdAt(domain.getCreatedAt())
                .lastLogin(domain.getLastLogin())
                .build();
    }

    public static User toDomain(UserRequest request) {
        if (request == null) return null;
        return User.builder()
                .tenantId(request.getTenantId())
                .firstName(request.getFirstName())
                .lastName(request.getLastName())
                .email(request.getEmail())
                .phone(request.getPhone())
                .passwordHash(request.getPasswordHash())
                .avatar(request.getAvatar())
                .status(request.getStatus())
                .emailVerified(request.getEmailVerified())
                .lastLogin(request.getLastLogin())
                .build();
    }
}
