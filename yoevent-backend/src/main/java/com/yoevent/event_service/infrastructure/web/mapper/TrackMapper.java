package com.yoevent.event_service.infrastructure.web.mapper;

import com.yoevent.event_service.infrastructure.web.dto.TrackRequest;
import com.yoevent.event_service.infrastructure.web.dto.TrackResponse;
import com.yoevent.event_service.infrastructure.persistence.entity.Track;


public class TrackMapper {

    public static TrackResponse toDto(Track entity) {
        if (entity == null) return null;
        TrackResponse dto = new TrackResponse();
        dto.setTrackId(entity.getTrackId());
        dto.setEventId(entity.getEvent() != null ? entity.getEvent().getEventId() : null);
        dto.setName(entity.getName());
        dto.setDescription(entity.getDescription());
        dto.setCapacity(entity.getCapacity());
        dto.setLocationId(entity.getLocationId());
        dto.setTenantId(entity.getTenantId());
        return dto;
    }

    public static Track toEntity(TrackRequest request) {
        if (request == null) return null;
        Track entity = new Track();
        if (request.getEventId() != null) {
            com.yoevent.event_service.infrastructure.persistence.entity.Event related = new com.yoevent.event_service.infrastructure.persistence.entity.Event();
            related.setEventId(request.getEventId());
            entity.setEvent(related);
        }
        entity.setName(request.getName());
        entity.setDescription(request.getDescription());
        entity.setCapacity(request.getCapacity());
        entity.setLocationId(request.getLocationId());
        return entity;
    }
}