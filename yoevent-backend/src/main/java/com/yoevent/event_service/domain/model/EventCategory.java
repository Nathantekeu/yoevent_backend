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
/** Domain model: EventCategory. Pure POJO — no framework dependencies. */
public class EventCategory {

    private UUID categoryId;

    private UUID tenantId;

    private String name;

    private String icon;

}