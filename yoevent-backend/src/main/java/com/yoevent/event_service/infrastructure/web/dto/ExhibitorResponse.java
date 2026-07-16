package com.yoevent.event_service.infrastructure.web.dto;

import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import lombok.Builder;
import java.util.UUID;


@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ExhibitorResponse {
    private UUID exhibitorId;
    private UUID eventId;
    private UUID userId;
    private String companyName;
    private String name;
    private String logo;
    private String logoUrl;
    private String boothNumber;
    private String website;
    private String status;
    private UUID locationId;
    private String email;
    private UUID tenantId;
}