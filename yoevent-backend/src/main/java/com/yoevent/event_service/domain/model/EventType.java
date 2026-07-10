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
/** Domain model: EventType. Pure POJO — no framework dependencies. */
public class EventType {
    private UUID tenantId;


    private UUID typeId;

    private String name;

    private String description;

}