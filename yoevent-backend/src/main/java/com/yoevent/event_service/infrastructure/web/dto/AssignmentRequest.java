package com.yoevent.event_service.infrastructure.web.dto;

import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

@Data
public class AssignmentRequest {
    private UUID tenantId;
    private UUID eventParticipantId;
    private UUID sessionId;
    private UUID locationId;
    private String task;
    private String team;
    private UUID supervisorId;
    private LocalDateTime shiftStart;
    private LocalDateTime shiftEnd;
    private BigDecimal hours;
    private String notes;
}
