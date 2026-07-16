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
public class RoomResponse {
    private UUID roomId;
    private UUID eventId;
    private UUID tenantId;
    private UUID locationId;
    private String name;
    private Integer capacity;
    private String description;
    private String floor;
    private String amenities;
    private String status;
    private String roomNumber;
    private String roomType;
    private String accessibilityFeatures;
    private UUID assignedSessionId;
    private UUID roomManagerId;
}
