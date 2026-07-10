package com.yoevent.event_service.domain.model;

import java.math.BigDecimal;
import java.util.UUID;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
/** Domain model: Sponsor. Pure POJO — no framework dependencies. */
public class Sponsor {
    private UUID tenantId;


    private UUID sponsorId;

    private Event event;

    private UUID userId;

    private SponsorshipPackage sponsorshipPackage;

    private String companyName;

    private String logo;

    private BigDecimal sponsorshipAmount;

    private String status;

    private String contactName;
    private String email;
    private String phone;
    private String message;
    private String website;
}