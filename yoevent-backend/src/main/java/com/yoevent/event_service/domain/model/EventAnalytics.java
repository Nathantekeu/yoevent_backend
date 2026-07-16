package com.yoevent.event_service.domain.model;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
/** Domain model: EventAnalytics. Pure POJO — no framework dependencies. */
public class EventAnalytics {
    private UUID tenantId;


    private UUID analyticsId;

    private Event event;

    private Integer totalRegistrations;

    private Integer totalCheckIns;

    private BigDecimal totalRevenue;

    private Integer pageViews;

    private Integer registeredCount;

    private BigDecimal averageRating;

    private LocalDate recordDate;

    private UUID locationId;
}