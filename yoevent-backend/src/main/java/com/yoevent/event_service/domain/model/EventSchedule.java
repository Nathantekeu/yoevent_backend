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
/** Domain model: EventSchedule. Pure POJO — no framework dependencies. */
public class EventSchedule {
    private UUID tenantId;


    private UUID scheduleId;

    private Event event;

    private LocalDateTime startDatetime;

    private LocalDateTime endDatetime;

    private String timezone;

    private String recurrenceRule;

    private UUID locationId;

}