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
public class StaffMemberResponse {
    private UUID staffId;
    private UUID eventId;
    private UUID tenantId;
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
    private String shift;
    private String workingDays;
    private String workingHours;
}
