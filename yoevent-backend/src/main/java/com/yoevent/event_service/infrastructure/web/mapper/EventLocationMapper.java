package com.yoevent.event_service.infrastructure.web.mapper;

import com.yoevent.event_service.infrastructure.web.dto.EventLocationRequest;
import com.yoevent.event_service.infrastructure.web.dto.EventLocationResponse;
import com.yoevent.event_service.infrastructure.persistence.entity.EventLocation;


public class EventLocationMapper {

    public static EventLocationResponse toDto(EventLocation entity) {
        if (entity == null) return null;
        EventLocationResponse dto = new EventLocationResponse();
        dto.setLocationId(entity.getLocationId());
        dto.setEventId(entity.getEvent() != null ? entity.getEvent().getEventId() : null);
        dto.setType(entity.getType());
        dto.setVenueName(entity.getVenueName());
        dto.setAddress(entity.getAddress());
        dto.setCity(entity.getCity());
        dto.setCountry(entity.getCountry());
        dto.setLatitude(entity.getLatitude());
        dto.setLongitude(entity.getLongitude());
        dto.setVirtualPlatform(entity.getVirtualPlatform());
        dto.setVirtualLink(entity.getVirtualLink());
        dto.setTenantId(entity.getTenantId());
        return dto;
    }

    public static EventLocation toEntity(EventLocationRequest request) {
        if (request == null) return null;
        EventLocation entity = new EventLocation();
        if (request.getEventId() != null) {
            com.yoevent.event_service.infrastructure.persistence.entity.Event related = new com.yoevent.event_service.infrastructure.persistence.entity.Event();
            related.setEventId(request.getEventId());
            entity.setEvent(related);
        }
        entity.setType(request.getType());
        entity.setVenueName(request.getVenueName());
        entity.setAddress(request.getAddress());
        entity.setCity(request.getCity());
        entity.setCountry(request.getCountry());
        entity.setLatitude(request.getLatitude());
        entity.setLongitude(request.getLongitude());
        entity.setVirtualPlatform(request.getVirtualPlatform());
        entity.setVirtualLink(request.getVirtualLink());
        return entity;
    }
}