package com.yoevent.event_service.infrastructure.web.dto;

import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import lombok.Builder;
import java.util.UUID;
import java.math.BigDecimal;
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
    private UUID tenantId;
    private UUID locationId;
}