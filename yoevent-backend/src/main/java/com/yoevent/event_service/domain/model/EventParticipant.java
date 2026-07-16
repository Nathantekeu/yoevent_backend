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
public class EventParticipant {
    private UUID tenantId;
    private UUID id;
    private Event event;
    private Person person;
    private Role role;
    private String status;
    private UUID badgeId;
    private LocalDateTime checkInTime;
    private LocalDateTime checkOutTime;
    private String notes;
    private String availability;
}
