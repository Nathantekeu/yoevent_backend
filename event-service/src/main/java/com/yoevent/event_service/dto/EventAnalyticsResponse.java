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
public class EventAnalyticsResponse {
    private UUID analyticsId;
    private UUID eventId;
    private Integer totalRegistrations;
    private Integer totalCheckIns;
    private BigDecimal totalRevenue;
    private Integer pageViews;
    private LocalDate recordDate;
}
