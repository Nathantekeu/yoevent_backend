package com.yoevent.notification_service.infrastructure.web.mapper;

import com.yoevent.notification_service.domain.model.AuditLog;
import com.yoevent.notification_service.infrastructure.web.dto.AuditLogRequest;
import com.yoevent.notification_service.infrastructure.web.dto.AuditLogResponse;

public class AuditLogMapper {

    public static AuditLogResponse toDto(AuditLog domain) {
        if (domain == null) return null;
        AuditLogResponse dto = new AuditLogResponse();
        dto.setLogId(domain.getLogId());
        dto.setTenantId(domain.getTenantId());
        dto.setUserId(domain.getUserId());
        dto.setAction(domain.getAction());
        dto.setEntityType(domain.getEntityType());
        dto.setEntityId(domain.getEntityId());
        dto.setMetadata(domain.getMetadata());
        dto.setTimestamp(domain.getTimestamp());
        return dto;
    }

    public static AuditLog toDomain(AuditLogRequest request) {
        if (request == null) return null;
        return AuditLog.builder()
                .tenantId(request.getTenantId())
                .userId(request.getUserId())
                .action(request.getAction())
                .entityType(request.getEntityType())
                .entityId(request.getEntityId())
                .metadata(request.getMetadata())
                .timestamp(request.getTimestamp())
                .build();
    }
}
