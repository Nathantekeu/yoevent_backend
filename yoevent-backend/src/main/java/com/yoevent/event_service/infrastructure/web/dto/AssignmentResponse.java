package com.yoevent.event_service.infrastructure.web.dto;

import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

@Data
public class AssignmentResponse {
    private UUID id;
    private UUID tenantId;
    private EventParticipantResponse eventParticipant;
    private UUID sessionId;
    private String sessionTitle;
    private UUID locationId;
    private String locationName;
    private String task;
    private String team;
    private PersonResponse supervisor;
    private LocalDateTime shiftStart;
    private LocalDateTime shiftEnd;
    private BigDecimal hours;
    private String notes;
}
