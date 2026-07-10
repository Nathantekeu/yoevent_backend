package com.yoevent.ticketing_service.infrastructure.web.dto;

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
public class WaitlistEntryResponse {
    private UUID waitlistId;
    private UUID tenantId;
    private UUID eventId;
    private UUID ticketTypeId;
    private UUID userId;
    private String email;
    private String name;
    private Integer position;
    private String status;
    private LocalDateTime addedAt;
    private LocalDateTime notifiedAt;
    private UUID locationId;
}
