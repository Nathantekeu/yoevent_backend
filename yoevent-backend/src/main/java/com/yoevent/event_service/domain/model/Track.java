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
/** Domain model: Track. Pure POJO — no framework dependencies. */
public class Track {
    private UUID tenantId;


    private UUID trackId;

    private Event event;

    private String name;

    private String description;

    private Integer capacity;

    private UUID locationId;

}