package com.yoevent.event_service.infrastructure.web.dto;

import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import lombok.Builder;
import java.time.LocalDateTime;
import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CertificateResponse {
    private UUID certificateId;
    private UUID eventId;
    private UUID tenantId;
    private UUID attendeeId;
    private String attendeeName;
    private String attendeeEmail;
    private LocalDateTime issuedAt;
    private String certificateCode;
    private String templateUrl;
    private String status;
    private UUID locationId;
}
