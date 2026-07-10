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
public class EventResourceResponse {
    private UUID resourceId;
    private UUID eventId;
    private UUID tenantId;
    private String name;
    private String type;
    private String description;
    private Integer quantity;
    private String location;
    private String status;
    private UUID locationId;
}
