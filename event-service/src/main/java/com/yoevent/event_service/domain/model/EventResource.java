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
public class EventResource {
    private UUID tenantId;
    private UUID resourceId;
    private Event event;
    private String name;
    private String type;
    private String description;
    private Integer quantity;
    private String location;
    private String status;
    private UUID locationId;
}
