package com.yoevent.event_service.infrastructure.web.mapper;

import com.yoevent.event_service.infrastructure.web.dto.EventTypeRequest;
import com.yoevent.event_service.infrastructure.web.dto.EventTypeResponse;
import com.yoevent.event_service.infrastructure.persistence.entity.EventType;


public class EventTypeMapper {

    public static EventTypeResponse toDto(EventType entity) {
        if (entity == null) return null;
        EventTypeResponse dto = new EventTypeResponse();
        dto.setTypeId(entity.getTypeId());
        dto.setName(entity.getName());
        dto.setDescription(entity.getDescription());
        dto.setTenantId(entity.getTenantId());
        return dto;
    }

    public static EventType toEntity(EventTypeRequest request) {
        if (request == null) return null;
        EventType entity = new EventType();
        entity.setName(request.getName());
        entity.setDescription(request.getDescription());
        return entity;
    }
}