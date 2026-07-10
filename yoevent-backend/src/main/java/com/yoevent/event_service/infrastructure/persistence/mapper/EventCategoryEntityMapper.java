package com.yoevent.event_service.infrastructure.persistence.mapper;

import com.yoevent.event_service.domain.model.EventCategory;

public final class EventCategoryEntityMapper {

    private EventCategoryEntityMapper() {
    }

    public static EventCategory toDomain(com.yoevent.event_service.infrastructure.persistence.entity.EventCategory e) {
        if (e == null) return null;
        return EventCategory.builder()
                                .categoryId(e.getCategoryId())
                .tenantId(e.getTenantId())
                .name(e.getName())
                .icon(e.getIcon())
                .build();
    }

    public static com.yoevent.event_service.infrastructure.persistence.entity.EventCategory toEntity(EventCategory d) {
        if (d == null) return null;
        return com.yoevent.event_service.infrastructure.persistence.entity.EventCategory.builder()
                                .categoryId(d.getCategoryId())
                .tenantId(d.getTenantId())
                .name(d.getName())
                .icon(d.getIcon())
                .build();
    }
}
