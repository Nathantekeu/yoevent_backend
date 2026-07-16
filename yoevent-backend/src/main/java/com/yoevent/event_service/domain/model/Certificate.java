package com.yoevent.event_service.domain.model;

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
public class Certificate {
    private UUID tenantId;
    private UUID certificateId;
    private Event event;
    private UUID attendeeId;
    private String attendeeName;
    private String attendeeEmail;
    private LocalDateTime issuedAt;
    private String certificateCode;
    private String templateUrl;
    private String status;
    private UUID locationId;
}
