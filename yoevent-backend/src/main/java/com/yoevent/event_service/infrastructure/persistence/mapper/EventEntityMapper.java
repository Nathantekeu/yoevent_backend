package com.yoevent.event_service.infrastructure.persistence.mapper;

import com.yoevent.event_service.domain.model.Event;

public final class EventEntityMapper {

        private EventEntityMapper() {
        }

        public static Event toDomain(com.yoevent.event_service.infrastructure.persistence.entity.Event e) {
                if (e == null) {
                        return null;
                }
                return Event.builder()
                                .eventId(e.getEventId())
                                .tenantId(e.getTenantId())
                                .organizerId(e.getOrganizerId())
                                .eventType(e.getEventType() != null
                                                ? RelationRefs.eventTypeDomain(e.getEventType().getTypeId())
                                                : null)
                                .eventCategory(e.getEventCategory() != null
                                                ? RelationRefs.eventCategoryDomain(e.getEventCategory().getCategoryId())
                                                : null)
                                .title(e.getTitle())
                                .description(e.getDescription())
                                .format(e.getFormat())
                                .status(e.getStatus())
                                .visibility(e.getVisibility())
                                .coverImage(e.getCoverImage())
                                .maxCapacity(e.getMaxCapacity())
                                .maxExhibitors(e.getMaxExhibitors())
                                .isPaid(e.getIsPaid())
                                .currency(e.getCurrency())
                                .createdAt(e.getCreatedAt())
                                .build();
        }

        public static com.yoevent.event_service.infrastructure.persistence.entity.Event toEntity(Event d) {
                if (d == null) {
                        return null;
                }
                return com.yoevent.event_service.infrastructure.persistence.entity.Event.builder()
                                .eventId(d.getEventId())
                                .tenantId(d.getTenantId())
                                .organizerId(d.getOrganizerId())
                                .eventType(d.getEventType() != null
                                                ? RelationRefs.eventTypeEntity(d.getEventType().getTypeId())
                                                : null)
                                .eventCategory(d.getEventCategory() != null
                                                ? RelationRefs.eventCategoryEntity(d.getEventCategory().getCategoryId())
                                                : null)
                                .title(d.getTitle())
                                .description(d.getDescription())
                                .format(d.getFormat())
                                .status(d.getStatus())
                                .visibility(d.getVisibility())
                                .coverImage(d.getCoverImage())
                                .maxCapacity(d.getMaxCapacity())
                                .maxExhibitors(d.getMaxExhibitors())
                                .isPaid(d.getIsPaid())
                                .currency(d.getCurrency())
                                .createdAt(d.getCreatedAt())
                                .updatedAt(d.getUpdatedAt())
                                .publishedAt(d.getPublishedAt())
                                .build();
        }
}
