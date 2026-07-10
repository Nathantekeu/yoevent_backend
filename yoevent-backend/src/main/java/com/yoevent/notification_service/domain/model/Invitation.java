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
/** Domain model: Invitation. Pure POJO — no framework dependencies. */
public class Invitation {
    private UUID tenantId;


    private UUID invitationId;

    private UUID eventId;

    private UUID sentBy;

    private String email;

    private String status;

    private String token;

    private LocalDateTime expiresAt;

}