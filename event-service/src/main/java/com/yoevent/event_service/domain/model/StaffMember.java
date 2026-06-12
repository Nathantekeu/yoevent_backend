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
public class StaffMember {
    private UUID tenantId;
    private UUID staffId;
    private Event event;
    private UUID userId;
    private String name;
    private String email;
    private String role;
    private LocalDateTime shiftStart;
    private LocalDateTime shiftEnd;
    private LocalDateTime checkInTime;
    private String status;
    private String notes;
    private UUID locationId;
}
