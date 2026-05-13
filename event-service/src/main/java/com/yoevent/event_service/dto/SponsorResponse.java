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
public class SponsorResponse {
    private UUID sponsorId;
    private UUID eventId;
    private UUID userId;
    private UUID packageId;
    private String companyName;
    private String logo;
    private BigDecimal sponsorshipAmount;
    private String status;
}
