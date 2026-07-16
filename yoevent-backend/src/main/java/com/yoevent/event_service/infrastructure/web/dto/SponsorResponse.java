package com.yoevent.event_service.infrastructure.web.dto;

import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import lombok.Builder;
import java.util.UUID;
import java.math.BigDecimal;


@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SponsorResponse {
    private UUID sponsorId;
    private UUID eventId;
    private UUID userId;
    private UUID packageId;
    private UUID organizationId;
    private String companyName;
    private String logo;
    private BigDecimal sponsorshipAmount;
    private String status;
    private String contactName;
    private String email;
    private String phone;
    private String message;
    private String name;
    private String logoUrl;
    private String website;
    private UUID tenantId;
}