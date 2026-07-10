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
/** Domain model: SponsorshipPackage. Pure POJO — no framework dependencies. */
public class SponsorshipPackage {
    private UUID tenantId;


    private UUID packageId;

    private Event event;

    private String name;

    private BigDecimal price;

    private String benefits;

    private Integer maxSponsors;

    private LocalDateTime applicationStart;

    private LocalDateTime applicationEnd;

}