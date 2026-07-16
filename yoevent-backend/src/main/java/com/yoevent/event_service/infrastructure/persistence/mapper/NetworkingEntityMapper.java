package com.yoevent.event_service.infrastructure.persistence.mapper;

import com.yoevent.event_service.domain.model.Networking;

public final class NetworkingEntityMapper {

    private NetworkingEntityMapper() {
    }

    public static Networking toDomain(com.yoevent.event_service.infrastructure.persistence.entity.Networking e) {
        if (e == null) return null;
        return Networking.builder()
                .connectionId(e.getConnectionId())
                .tenantId(e.getTenantId())
                .event(e.getEvent() != null ? RelationRefs.eventDomain(e.getEvent().getEventId()) : null)
                .userId1(e.getUserId1())
                .userId2(e.getUserId2())
                .status(e.getStatus())
                .connectedAt(e.getConnectedAt())
                .name(e.getName())
                .email(e.getEmail())
                .phone(e.getPhone())
                .role(e.getRole())
                .skills(e.getSkills())
                .availability(e.getAvailability())
                .photoUrl(e.getPhotoUrl())
                .locationId(e.getLocationId())
                .build();
    }

    public static com.yoevent.event_service.infrastructure.persistence.entity.Networking toEntity(Networking d) {
        if (d == null) return null;
        return com.yoevent.event_service.infrastructure.persistence.entity.Networking.builder()
                .connectionId(d.getConnectionId())
                .tenantId(d.getTenantId())
                .event(d.getEvent() != null ? RelationRefs.eventEntity(d.getEvent().getEventId()) : null)
                .userId1(d.getUserId1())
                .userId2(d.getUserId2())
                .status(d.getStatus())
                .connectedAt(d.getConnectedAt())
                .name(d.getName())
                .email(d.getEmail())
                .phone(d.getPhone())
                .role(d.getRole())
                .skills(d.getSkills())
                .availability(d.getAvailability())
                .photoUrl(d.getPhotoUrl())
                .locationId(d.getLocationId())
                .build();
    }
}
