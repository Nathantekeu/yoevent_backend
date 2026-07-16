package com.yoevent.event_service.infrastructure.persistence.mapper;

import com.yoevent.event_service.domain.model.VolunteerOpening;

public final class VolunteerOpeningEntityMapper {

    private VolunteerOpeningEntityMapper() {}

    public static VolunteerOpening toDomain(com.yoevent.event_service.infrastructure.persistence.entity.VolunteerOpening e) {
        if (e == null) return null;
        return VolunteerOpening.builder()
                .openingId(e.getOpeningId())
                .tenantId(e.getTenantId())
                .title(e.getTitle())
                .description(e.getDescription())
                .requirements(e.getRequirements())
                .applicationStart(e.getApplicationStart())
                .applicationEnd(e.getApplicationEnd())
                .maxVolunteers(e.getMaxVolunteers())
                .status(e.getStatus())
                .event(e.getEvent() != null ? RelationRefs.eventDomain(e.getEvent().getEventId()) : null)
                .locationId(e.getLocationId())
                .build();
    }

    public static com.yoevent.event_service.infrastructure.persistence.entity.VolunteerOpening toEntity(VolunteerOpening d) {
        if (d == null) return null;
        return com.yoevent.event_service.infrastructure.persistence.entity.VolunteerOpening.builder()
                .openingId(d.getOpeningId())
                .tenantId(d.getTenantId())
                .title(d.getTitle())
                .description(d.getDescription())
                .requirements(d.getRequirements())
                .applicationStart(d.getApplicationStart())
                .applicationEnd(d.getApplicationEnd())
                .maxVolunteers(d.getMaxVolunteers())
                .status(d.getStatus())
                .event(d.getEvent() != null ? RelationRefs.eventEntity(d.getEvent().getEventId()) : null)
                .locationId(d.getLocationId())
                .build();
    }
}
