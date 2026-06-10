package com.yoevent.event_service.infrastructure.persistence.mapper;

import com.yoevent.event_service.domain.model.EventType;

public final class EventTypeEntityMapper {

    private EventTypeEntityMapper() {
    }

    public static EventType toDomain(com.yoevent.event_service.infrastructure.persistence.entity.EventType e) {
        if (e == null) return null;
        return EventType.builder()
                                .typeId(e.getTypeId())
                .tenantId(e.getTenantId())
                .name(e.getName())
                .description(e.getDescription())
                .build();
    }

    public static com.yoevent.event_service.infrastructure.persistence.entity.EventType toEntity(EventType d) {
        if (d == null) return null;
        return com.yoevent.event_service.infrastructure.persistence.entity.EventType.builder()
                                .typeId(d.getTypeId())
                .tenantId(d.getTenantId())
                .name(d.getName())
                .description(d.getDescription())
                .build();
    }
}
