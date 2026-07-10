package com.yoevent.ticketing_service.infrastructure.web.dto;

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
public class RegistrationResponse {
    private UUID registrationId;
    private UUID tenantId;
    private UUID eventId;
    private UUID userId;
    private UUID ticketTypeId;
    private String status;
    private LocalDateTime registeredAt;
    private String confirmationCode;
    private Boolean checkedIn;
    private LocalDateTime checkedInAt;
    private String qrCode;
    private UUID locationId;
}