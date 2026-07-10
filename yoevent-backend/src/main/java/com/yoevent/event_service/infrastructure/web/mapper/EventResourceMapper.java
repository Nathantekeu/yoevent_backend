package com.yoevent.event_service.infrastructure.web.mapper;

import com.yoevent.event_service.infrastructure.web.dto.EventResourceRequest;
import com.yoevent.event_service.infrastructure.web.dto.EventResourceResponse;
import com.yoevent.event_service.infrastructure.persistence.entity.EventResource;

public class EventResourceMapper {

    public static EventResourceResponse toDto(EventResource entity) {
        if (entity == null) return null;
        EventResourceResponse dto = new EventResourceResponse();
        dto.setResourceId(entity.getResourceId());
        dto.setEventId(entity.getEvent() != null ? entity.getEvent().getEventId() : null);
        dto.setTenantId(entity.getTenantId());
        dto.setName(entity.getName());
        dto.setType(entity.getType());
        dto.setDescription(entity.getDescription());
        dto.setQuantity(entity.getQuantity());
        dto.setLocation(entity.getLocation());
        dto.setStatus(entity.getStatus());
        dto.setLocationId(entity.getLocationId());
        return dto;
    }

    public static EventResource toEntity(EventResourceRequest request) {
        if (request == null) return null;
        EventResource entity = new EventResource();
        if (request.getEventId() != null) {
            com.yoevent.event_service.infrastructure.persistence.entity.Event related = new com.yoevent.event_service.infrastructure.persistence.entity.Event();
            related.setEventId(request.getEventId());
            entity.setEvent(related);
        }
        entity.setTenantId(request.getTenantId());
        entity.setName(request.getName());
        entity.setType(request.getType());
        entity.setDescription(request.getDescription());
        entity.setQuantity(request.getQuantity());
        entity.setLocation(request.getLocation());
        entity.setStatus(request.getStatus());
        entity.setLocationId(request.getLocationId());
        return entity;
    }
}
