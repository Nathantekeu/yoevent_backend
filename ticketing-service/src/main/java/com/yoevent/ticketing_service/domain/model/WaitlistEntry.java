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
public class WaitlistEntry {
    private UUID tenantId;
    private UUID waitlistId;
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
