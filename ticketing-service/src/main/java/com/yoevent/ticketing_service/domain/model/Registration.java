package com.yoevent.ticketing_service.domain.model;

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
/** Domain model: Registration. Pure POJO — no framework dependencies. */
public class Registration {
    private UUID tenantId;


    private UUID registrationId;

    private UUID eventId;

    private UUID userId;

    private TicketType ticketType;

    private String status;

    private LocalDateTime registeredAt;

    private String confirmationCode;

    private Boolean checkedIn;

    private LocalDateTime checkedInAt;

    private String qrCode;

    private UUID locationId;

}