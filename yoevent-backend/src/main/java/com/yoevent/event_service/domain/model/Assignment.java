package com.yoevent.event_service.domain.model;

import java.math.BigDecimal;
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
public class Assignment {
    private UUID tenantId;
    private UUID id;
    private EventParticipant eventParticipant;
    private Session session;
    private Room location;
    private String task;
    private String team;
    private Person supervisor;
    private LocalDateTime shiftStart;
    private LocalDateTime shiftEnd;
    private BigDecimal hours;
    private String notes;
}
