package com.yoevent.event_service.infrastructure.persistence.mapper;

import com.yoevent.event_service.domain.model.Track;

public final class TrackEntityMapper {

    private TrackEntityMapper() {
    }

    public static Track toDomain(com.yoevent.event_service.infrastructure.persistence.entity.Track e) {
        if (e == null) return null;
        return Track.builder()
                                .trackId(e.getTrackId())
                .tenantId(e.getTenantId())
                .name(e.getName())
                .description(e.getDescription())
                .capacity(e.getCapacity())
                .event(e.getEvent() != null ? RelationRefs.eventDomain(e.getEvent().getEventId()) : null)
                .locationId(e.getLocationId())
                .build();
    }

    public static com.yoevent.event_service.infrastructure.persistence.entity.Track toEntity(Track d) {
        if (d == null) return null;
        return com.yoevent.event_service.infrastructure.persistence.entity.Track.builder()
                                .trackId(d.getTrackId())
                .tenantId(d.getTenantId())
                .name(d.getName())
                .description(d.getDescription())
                .capacity(d.getCapacity())
                .event(d.getEvent() != null ? RelationRefs.eventEntity(d.getEvent().getEventId()) : null)
                .locationId(d.getLocationId())
                .build();
    }
}
