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
public class VolunteerOpeningResponse {
    private UUID openingId;
    private UUID eventId;
    private UUID tenantId;
    private String title;
    private String description;
    private String requirements;
    private LocalDateTime applicationStart;
    private LocalDateTime applicationEnd;
    private Integer maxVolunteers;
    private String status;
    private UUID locationId;
}
