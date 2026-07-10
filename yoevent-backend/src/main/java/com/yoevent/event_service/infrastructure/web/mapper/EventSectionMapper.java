package com.yoevent.event_service.infrastructure.web.mapper;

import com.yoevent.event_service.infrastructure.persistence.entity.Event;
import com.yoevent.event_service.infrastructure.persistence.entity.EventSection;
import com.yoevent.event_service.application.dto.EventSectionRequest;
import com.yoevent.event_service.application.dto.EventSectionResponse;

public class EventSectionMapper {

    public static EventSectionResponse toDto(EventSection entity) {
        if (entity == null) return null;
        EventSectionResponse dto = new EventSectionResponse();
        dto.setSectionId(entity.getSectionId());
        dto.setTenantId(entity.getTenantId());
        dto.setEventId(entity.getEvent() != null ? entity.getEvent().getEventId() : null);
        dto.setTitle(entity.getTitle());
        dto.setImageUrl(entity.getImageUrl());
        dto.setContent(entity.getContent());
        dto.setDisplayOrder(entity.getDisplayOrder());
        dto.setSectionType(entity.getSectionType() != null ? entity.getSectionType() : "CUSTOM");
        dto.setStatus(entity.getStatus() != null ? entity.getStatus() : "ACTIVE");
        return dto;
    }

    public static EventSection toEntity(EventSectionRequest request) {
        if (request == null) return null;
        EventSection entity = new EventSection();
        entity.setSectionId(request.getSectionId());
        entity.setTenantId(request.getTenantId());
        
        if (request.getEventId() != null) {
            Event event = new Event();
            event.setEventId(request.getEventId());
            entity.setEvent(event);
        }
        
        entity.setTitle(request.getTitle());
        entity.setImageUrl(request.getImageUrl());
        entity.setContent(request.getContent());
        entity.setDisplayOrder(request.getDisplayOrder());
        entity.setSectionType(request.getSectionType() != null ? request.getSectionType() : "CUSTOM");
        entity.setStatus(request.getStatus() != null ? request.getStatus() : "ACTIVE");
        return entity;
    }
}
