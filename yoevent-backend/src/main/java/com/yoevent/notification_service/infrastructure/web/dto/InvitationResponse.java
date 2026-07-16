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
public class InvitationResponse {
    private UUID invitationId;
    private UUID eventId;
    private UUID sentBy;
    private String email;
    private String status;
    private String token;
    private LocalDateTime expiresAt;
    private UUID tenantId;
}