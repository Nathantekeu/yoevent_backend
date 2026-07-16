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
public class Room {
    private UUID tenantId;
    private UUID roomId;
    private UUID locationId;
    private Event event;
    private String name;
    private Integer capacity;
    private String description;
    private String floor;
    private String amenities;
    private String status;
    private String roomNumber;
    private String roomType;
    private String accessibilityFeatures;
    private Session assignedSession;
    private Person roomManager;
}
