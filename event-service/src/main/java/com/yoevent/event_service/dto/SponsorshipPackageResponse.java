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
public class SponsorshipPackageResponse {
    private UUID packageId;
    private UUID eventId;
    private String name;
    private BigDecimal price;
    private String benefits;
    private Integer maxSponsors;
}
