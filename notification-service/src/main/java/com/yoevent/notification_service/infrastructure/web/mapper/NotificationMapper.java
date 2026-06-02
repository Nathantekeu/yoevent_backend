package com.yoevent.notification_service.infrastructure.web.mapper;

import com.yoevent.notification_service.infrastructure.web.dto.NotificationRequest;
import com.yoevent.notification_service.infrastructure.web.dto.NotificationResponse;
import com.yoevent.notification_service.infrastructure.persistence.entity.Notification;


public class NotificationMapper {

    public static NotificationResponse toDto(Notification entity) {
        if (entity == null) return null;
        NotificationResponse dto = new NotificationResponse();
        dto.setNotificationId(entity.getNotificationId());
        dto.setTenantId(entity.getTenantId());
        dto.setUserId(entity.getUserId());
        dto.setType(entity.getType());
        dto.setTitle(entity.getTitle());
        dto.setMessage(entity.getMessage());
        dto.setIsRead(entity.getIsRead());
        dto.setSentAt(entity.getSentAt());
        return dto;
    }

    public static Notification toEntity(NotificationRequest request) {
        if (request == null) return null;
        Notification entity = new Notification();
        entity.setTenantId(request.getTenantId());
        entity.setUserId(request.getUserId());
        entity.setType(request.getType());
        entity.setTitle(request.getTitle());
        entity.setMessage(request.getMessage());
        entity.setIsRead(request.getIsRead());
        entity.setSentAt(request.getSentAt());
        return entity;
    }
}