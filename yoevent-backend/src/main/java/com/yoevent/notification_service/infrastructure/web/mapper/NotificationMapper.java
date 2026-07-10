package com.yoevent.notification_service.infrastructure.web.mapper;

import com.yoevent.notification_service.domain.model.Notification;
import com.yoevent.notification_service.infrastructure.web.dto.NotificationRequest;
import com.yoevent.notification_service.infrastructure.web.dto.NotificationResponse;

public class NotificationMapper {

    public static NotificationResponse toDto(Notification domain) {
        if (domain == null) return null;
        NotificationResponse dto = new NotificationResponse();
        dto.setNotificationId(domain.getNotificationId());
        dto.setTenantId(domain.getTenantId());
        dto.setUserId(domain.getUserId());
        dto.setType(domain.getType());
        dto.setTitle(domain.getTitle());
        dto.setMessage(domain.getMessage());
        dto.setIsRead(domain.getIsRead());
        dto.setSentAt(domain.getSentAt());
        return dto;
    }

    public static Notification toDomain(NotificationRequest request) {
        if (request == null) return null;
        return Notification.builder()
                .tenantId(request.getTenantId())
                .userId(request.getUserId())
                .type(request.getType())
                .title(request.getTitle())
                .message(request.getMessage())
                .isRead(request.getIsRead())
                .sentAt(request.getSentAt())
                .build();
    }
}
