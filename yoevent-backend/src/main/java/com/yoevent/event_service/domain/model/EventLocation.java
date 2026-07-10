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
/** Domain model: EventLocation. Pure POJO — no framework dependencies. */
public class EventLocation {
    private UUID tenantId;


    private UUID locationId;

    private Event event;

    private String type;

    private String venueName;

    private String address;

    private String city;

    private String country;

    private Double latitude;

    private Double longitude;

    private String virtualPlatform;

    private String virtualLink;

}