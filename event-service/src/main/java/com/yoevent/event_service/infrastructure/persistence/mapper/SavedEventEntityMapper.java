package com.yoevent.event_service.infrastructure.persistence.mapper;

import com.yoevent.event_service.domain.model.SavedEvent;

public final class SavedEventEntityMapper {

    private SavedEventEntityMapper() {
    }

    public static SavedEvent toDomain(com.yoevent.event_service.infrastructure.persistence.entity.SavedEvent e) {
        if (e == null) return null;
        return SavedEvent.builder()
                .id(e.getId())
                .tenantId(e.getEventTenantId())
                .userId(e.getUserId())
                .event(e.getEvent() != null ? RelationRefs.eventDomain(e.getEvent().getEventId()) : null)
                .createdAt(e.getCreatedAt())
                .build();
    }

    public static com.yoevent.event_service.infrastructure.persistence.entity.SavedEvent toEntity(SavedEvent d) {
        if (d == null) return null;
        return com.yoevent.event_service.infrastructure.persistence.entity.SavedEvent.builder()
                .id(d.getId())
                .eventTenantId(d.getTenantId())
                .userId(d.getUserId())
                .event(d.getEvent() != null ? RelationRefs.eventEntity(d.getEvent().getEventId()) : null)
                .createdAt(d.getCreatedAt())
                .build();
    }
}
