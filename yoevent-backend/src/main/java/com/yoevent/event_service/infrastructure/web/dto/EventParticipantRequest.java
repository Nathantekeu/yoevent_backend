package com.yoevent.event_service.infrastructure.web.dto;

import lombok.Data;
import java.time.LocalDateTime;
import java.util.UUID;

@Data
public class EventParticipantRequest {
    private UUID tenantId;
    private UUID eventId;
    private UUID personId;
    private UUID roleId;
    private String status;
    private UUID badgeId;
    private LocalDateTime checkInTime;
    private LocalDateTime checkOutTime;
    private String notes;
    private String availability;
}
