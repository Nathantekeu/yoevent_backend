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
public class VolunteerOpening {
    private UUID openingId;
    private UUID tenantId;
    private Event event;
    private String title;
    private String description;
    private String requirements;
    private LocalDateTime applicationStart;
    private LocalDateTime applicationEnd;
    private Integer maxVolunteers;
    private String status;
    private UUID locationId;
}
