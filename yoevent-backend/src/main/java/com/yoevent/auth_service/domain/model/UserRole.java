package com.yoevent.auth_service.domain.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.time.LocalDateTime;
import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UserRole {
    private UUID id;
    private UUID userId;
    private UUID roleId;
    private String roleName;
    private UUID tenantId;
    private UUID eventId;
    private LocalDateTime assignedAt;
    private UUID assignedBy;
}
