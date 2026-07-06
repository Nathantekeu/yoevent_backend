package com.yoevent.event_service.domain.model;

import java.util.UUID;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
/** Domain model: Exhibitor. Pure POJO — no framework dependencies. */
public class Exhibitor {
    private UUID tenantId;


    private UUID exhibitorId;

    private Event event;

    private UUID userId;

    private String companyName;

    private String logo;

    private String boothNumber;

    private String website;

    private String status;

    private UUID locationId;

    private String email;
}