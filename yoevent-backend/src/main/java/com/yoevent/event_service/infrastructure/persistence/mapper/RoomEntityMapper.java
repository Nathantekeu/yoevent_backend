package com.yoevent.event_service.infrastructure.persistence.mapper;

import com.yoevent.event_service.domain.model.Room;

public final class RoomEntityMapper {

    private RoomEntityMapper() {
    }

    public static Room toDomain(com.yoevent.event_service.infrastructure.persistence.entity.Room e) {
        if (e == null) return null;
        return Room.builder()
                .roomId(e.getRoomId())
                .tenantId(e.getTenantId())
                .locationId(e.getLocationId())
                .name(e.getName())
                .capacity(e.getCapacity())
                .description(e.getDescription())
                .floor(e.getFloor())
                .amenities(e.getAmenities())
                .status(e.getStatus())
                .roomNumber(e.getRoomNumber())
                .roomType(e.getRoomType())
                .accessibilityFeatures(e.getAccessibilityFeatures())
                .assignedSession(e.getAssignedSession() != null ? RelationRefs.sessionDomain(e.getAssignedSession().getSessionId()) : null)
                .roomManager(e.getRoomManager() != null ? RelationRefs.personDomain(e.getRoomManager().getId()) : null)
                .event(e.getEvent() != null ? RelationRefs.eventDomain(e.getEvent().getEventId()) : null)
                .build();
    }

    public static com.yoevent.event_service.infrastructure.persistence.entity.Room toEntity(Room d) {
        if (d == null) return null;
        return com.yoevent.event_service.infrastructure.persistence.entity.Room.builder()
                .roomId(d.getRoomId())
                .tenantId(d.getTenantId())
                .locationId(d.getLocationId())
                .name(d.getName())
                .capacity(d.getCapacity())
                .description(d.getDescription())
                .floor(d.getFloor())
                .amenities(d.getAmenities())
                .status(d.getStatus())
                .roomNumber(d.getRoomNumber())
                .roomType(d.getRoomType())
                .accessibilityFeatures(d.getAccessibilityFeatures())
                .assignedSession(d.getAssignedSession() != null ? RelationRefs.sessionEntity(d.getAssignedSession().getSessionId()) : null)
                .roomManager(d.getRoomManager() != null ? RelationRefs.personEntity(d.getRoomManager().getId()) : null)
                .event(d.getEvent() != null ? RelationRefs.eventEntity(d.getEvent().getEventId()) : null)
                .build();
    }
}
