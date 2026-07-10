package com.yoevent.event_service.infrastructure.persistence.mapper;

import com.yoevent.event_service.domain.model.EventResource;

public final class EventResourceEntityMapper {

    private EventResourceEntityMapper() {
    }

    public static EventResource toDomain(com.yoevent.event_service.infrastructure.persistence.entity.EventResource e) {
        if (e == null) return null;
        return EventResource.builder()
                .resourceId(e.getResourceId())
                .tenantId(e.getTenantId())
                .name(e.getName())
                .type(e.getType())
                .description(e.getDescription())
                .quantity(e.getQuantity())
                .location(e.getLocation())
                .status(e.getStatus())
                .event(e.getEvent() != null ? RelationRefs.eventDomain(e.getEvent().getEventId()) : null)
                .locationId(e.getLocationId())
                .build();
    }

    public static com.yoevent.event_service.infrastructure.persistence.entity.EventResource toEntity(EventResource d) {
        if (d == null) return null;
        return com.yoevent.event_service.infrastructure.persistence.entity.EventResource.builder()
                .resourceId(d.getResourceId())
                .tenantId(d.getTenantId())
                .name(d.getName())
                .type(d.getType())
                .description(d.getDescription())
                .quantity(d.getQuantity())
                .location(d.getLocation())
                .status(d.getStatus())
                .event(d.getEvent() != null ? RelationRefs.eventEntity(d.getEvent().getEventId()) : null)
                .locationId(d.getLocationId())
                .build();
    }
}
