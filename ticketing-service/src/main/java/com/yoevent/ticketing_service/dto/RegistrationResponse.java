package com.yoevent.ticketing_service.dto;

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
public class RegistrationResponse {
    private UUID registrationId;
    private UUID eventId;
    private UUID userId;
    private UUID ticketTypeId;
    private String status;
    private LocalDateTime registeredAt;
    private String confirmationCode;
    private Boolean checkedIn;
    private LocalDateTime checkedInAt;
    private String qrCode;
}
