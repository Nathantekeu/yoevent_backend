package com.yoevent.event_service.infrastructure.web.dto;

import lombok.Data;
import java.time.LocalDateTime;
import java.util.UUID;

@Data
public class EventParticipantResponse {
    private UUID id;
    private UUID tenantId;
    private UUID eventId;
    private PersonResponse person;
    private RoleResponse role;
    private String status;
    private UUID badgeId;
    private LocalDateTime checkInTime;
    private LocalDateTime checkOutTime;
    private String notes;
    private String availability;
}
