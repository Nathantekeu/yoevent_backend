package com.yoevent.notification_service.infrastructure.web.dto;

import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import lombok.Builder;
import java.util.UUID;
import java.time.LocalDateTime;


@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AuditLogResponse {
    private UUID logId;
    private UUID tenantId;
    private UUID userId;
    private String action;
    private String entityType;
    private UUID entityId;
    private String metadata;
    private LocalDateTime timestamp;
}