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
public class TrackResponse {
    private UUID trackId;
    private UUID eventId;
    private String name;
    private String description;
    private Integer capacity;
    private UUID locationId;
    private UUID tenantId;
}