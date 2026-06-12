package com.yoevent.ticketing_service.infrastructure.web.dto;

import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import lombok.Builder;
import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class WaitlistEntryRequest {
    private UUID tenantId;
    private UUID eventId;
    private UUID ticketTypeId;
    private UUID userId;
    private String email;
    private String name;
    private UUID locationId;
}
