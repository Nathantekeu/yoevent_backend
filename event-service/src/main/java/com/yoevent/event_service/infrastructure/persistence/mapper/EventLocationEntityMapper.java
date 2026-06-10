package com.yoevent.event_service.infrastructure.persistence.mapper;

import com.yoevent.event_service.domain.model.EventLocation;

public final class EventLocationEntityMapper {

    private EventLocationEntityMapper() {
    }

    public static EventLocation toDomain(com.yoevent.event_service.infrastructure.persistence.entity.EventLocation e) {
        if (e == null) return null;
        return EventLocation.builder()
                .locationId(e.getLocationId())
                .tenantId(e.getTenantId())
                .event(e.getEvent() != null ? RelationRefs.eventDomain(e.getEvent().getEventId()) : null)
                .type(e.getType())
                .venueName(e.getVenueName())
                .address(e.getAddress())
                .city(e.getCity())
                .country(e.getCountry())
                .latitude(e.getLatitude())
                .longitude(e.getLongitude())
                .virtualPlatform(e.getVirtualPlatform())
                .virtualLink(e.getVirtualLink())
                .build();
    }

    public static com.yoevent.event_service.infrastructure.persistence.entity.EventLocation toEntity(EventLocation d) {
        if (d == null) return null;
        return com.yoevent.event_service.infrastructure.persistence.entity.EventLocation.builder()
                .locationId(d.getLocationId())
                .tenantId(d.getTenantId())
                .event(d.getEvent() != null ? RelationRefs.eventEntity(d.getEvent().getEventId()) : null)
                .type(d.getType())
                .venueName(d.getVenueName())
                .address(d.getAddress())
                .city(d.getCity())
                .country(d.getCountry())
                .latitude(d.getLatitude())
                .longitude(d.getLongitude())
                .virtualPlatform(d.getVirtualPlatform())
                .virtualLink(d.getVirtualLink())
                .build();
    }
}
