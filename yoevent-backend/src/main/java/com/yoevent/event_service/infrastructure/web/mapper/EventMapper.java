package com.yoevent.event_service.infrastructure.web.mapper;

import com.yoevent.event_service.application.dto.EventRequest;
import com.yoevent.event_service.application.dto.EventResponse;
import com.yoevent.event_service.infrastructure.persistence.entity.Event;

public class EventMapper {

    public static EventResponse toDto(Event entity) {
        if (entity == null)
            return null;
        EventResponse dto = new EventResponse();
        dto.setEventId(entity.getEventId());
        dto.setTenantId(entity.getTenantId());
        dto.setOrganizerId(entity.getOrganizerId());
        dto.setEventTypeId(entity.getEventType() != null ? entity.getEventType().getTypeId() : null);
        dto.setCategoryId(entity.getEventCategory() != null ? entity.getEventCategory().getCategoryId() : null);
        dto.setTitle(entity.getTitle());
        dto.setDescription(entity.getDescription());
        dto.setFormat(entity.getFormat());
        dto.setStatus(entity.getStatus());
        dto.setVisibility(entity.getVisibility());
        dto.setCoverImage(entity.getCoverImage());
        dto.setMaxCapacity(entity.getMaxCapacity());
        dto.setMaxExhibitors(entity.getMaxExhibitors());
        dto.setIsPaid(entity.getIsPaid());
        dto.setCurrency(entity.getCurrency());
        dto.setThemes(entity.getThemes());
        dto.setMotto(entity.getMotto());
        dto.setCreatedAt(entity.getCreatedAt());
        dto.setUpdatedAt(entity.getUpdatedAt());
        dto.setPublishedAt(entity.getPublishedAt());
        return dto;
    }

    public static Event toEntity(EventRequest request) {
        if (request == null)
            return null;
        Event entity = new Event();
        entity.setTenantId(request.getTenantId());
        entity.setOrganizerId(request.getOrganizerId());
        if (request.getEventTypeId() != null) {
            com.yoevent.event_service.infrastructure.persistence.entity.EventType related = new com.yoevent.event_service.infrastructure.persistence.entity.EventType();
            related.setTypeId(request.getEventTypeId());
            entity.setEventType(related);
        }
        if (request.getCategoryId() != null) {
            com.yoevent.event_service.infrastructure.persistence.entity.EventCategory related = new com.yoevent.event_service.infrastructure.persistence.entity.EventCategory();
            related.setCategoryId(request.getCategoryId());
            entity.setEventCategory(related);
        }
        entity.setTitle(request.getTitle());
        entity.setDescription(request.getDescription());
        entity.setFormat(request.getFormat());
        entity.setStatus(request.getStatus());
        entity.setVisibility(request.getVisibility());
        entity.setCoverImage(request.getCoverImage());
        entity.setMaxCapacity(request.getMaxCapacity());
        entity.setMaxExhibitors(request.getMaxExhibitors());
        entity.setIsPaid(request.getIsPaid());
        entity.setCurrency(request.getCurrency());
        entity.setThemes(request.getThemes());
        entity.setMotto(request.getMotto());
        return entity;
    }
}