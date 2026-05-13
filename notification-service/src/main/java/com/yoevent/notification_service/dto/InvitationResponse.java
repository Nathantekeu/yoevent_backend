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
public class InvitationResponse {
    private UUID invitationId;
    private UUID eventId;
    private UUID sentBy;
    private String email;
    private String status;
    private String token;
    private LocalDateTime expiresAt;
}
