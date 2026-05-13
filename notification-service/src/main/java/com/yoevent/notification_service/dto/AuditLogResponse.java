package com.yoevent.notification_service.dto;

import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import lombok.Builder;
import java.util.UUID;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.LocalDate;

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
