package com.yoevent.notification_service.infrastructure.web.mapper;

import com.yoevent.notification_service.infrastructure.web.dto.AuditLogRequest;
import com.yoevent.notification_service.infrastructure.web.dto.AuditLogResponse;
import com.yoevent.notification_service.infrastructure.persistence.entity.AuditLog;


public class AuditLogMapper {

    public static AuditLogResponse toDto(AuditLog entity) {
        if (entity == null) return null;
        AuditLogResponse dto = new AuditLogResponse();
        dto.setLogId(entity.getLogId());
        dto.setTenantId(entity.getTenantId());
        dto.setUserId(entity.getUserId());
        dto.setAction(entity.getAction());
        dto.setEntityType(entity.getEntityType());
        dto.setEntityId(entity.getEntityId());
        dto.setMetadata(entity.getMetadata());
        dto.setTimestamp(entity.getTimestamp());
        return dto;
    }

    public static AuditLog toEntity(AuditLogRequest request) {
        if (request == null) return null;
        AuditLog entity = new AuditLog();
        entity.setTenantId(request.getTenantId());
        entity.setUserId(request.getUserId());
        entity.setAction(request.getAction());
        entity.setEntityType(request.getEntityType());
        entity.setEntityId(request.getEntityId());
        entity.setMetadata(request.getMetadata());
        entity.setTimestamp(request.getTimestamp());
        return entity;
    }
}