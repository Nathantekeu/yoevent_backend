package com.yoevent.event_service.infrastructure.persistence.mapper;

import com.yoevent.event_service.domain.model.EventSection;

public final class EventSectionEntityMapper {

    private EventSectionEntityMapper() {
    }

    public static EventSection toDomain(com.yoevent.event_service.infrastructure.persistence.entity.EventSection e) {
        if (e == null) return null;
        return EventSection.builder()
                .sectionId(e.getSectionId())
                .tenantId(e.getTenantId())
                .event(e.getEvent() != null ? RelationRefs.eventDomain(e.getEvent().getEventId()) : null)
                .title(e.getTitle())
                .imageUrl(e.getImageUrl())
                .content(e.getContent())
                .displayOrder(e.getDisplayOrder())
                .sectionType(e.getSectionType() != null ? e.getSectionType() : "CUSTOM")
                .status(e.getStatus() != null ? e.getStatus() : "ACTIVE")
                .build();
    }

    public static com.yoevent.event_service.infrastructure.persistence.entity.EventSection toEntity(EventSection d) {
        if (d == null) return null;
        return com.yoevent.event_service.infrastructure.persistence.entity.EventSection.builder()
                .sectionId(d.getSectionId())
                .tenantId(d.getTenantId())
                .event(d.getEvent() != null ? RelationRefs.eventEntity(d.getEvent().getEventId()) : null)
                .title(d.getTitle())
                .imageUrl(d.getImageUrl())
                .content(d.getContent())
                .displayOrder(d.getDisplayOrder())
                .sectionType(d.getSectionType() != null ? d.getSectionType() : "CUSTOM")
                .status(d.getStatus() != null ? d.getStatus() : "ACTIVE")
                .build();
    }
}
