package com.yoevent.event_service.infrastructure.web.dto;

import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import lombok.Builder;
import java.time.LocalDateTime;
import java.util.UUID;
import java.math.BigDecimal;


@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SponsorshipPackageResponse {
    private UUID packageId;
    private UUID eventId;
    private String name;
    private BigDecimal price;
    private String benefits;
    private Integer maxSponsors;
    private LocalDateTime applicationStart;
    private LocalDateTime applicationEnd;
    private UUID tenantId;
}