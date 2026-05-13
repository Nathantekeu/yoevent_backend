package com.yoevent.event_service.dto;

import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import lombok.Builder;
import java.util.UUID;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.LocalDate;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class EventScheduleResponse {
    private UUID scheduleId;
    private UUID eventId;
    private LocalDateTime startDatetime;
    private LocalDateTime endDatetime;
    private String timezone;
    private String recurrenceRule;
}
