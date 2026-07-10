package com.yoevent.notification_service.domain.model;

import java.time.LocalDateTime;
import java.util.UUID;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
/** Domain model: AuditLog. Pure POJO — no framework dependencies. */
public class AuditLog {

    private UUID logId;

    private UUID tenantId;

    private UUID userId;

    private String action;

    private String entityType;

    private UUID entityId;

    private String metadata;

    private LocalDateTime timestamp;

}