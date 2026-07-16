package com.yoevent.event_service.infrastructure.web.mapper;

import com.yoevent.event_service.infrastructure.web.dto.SessionRequest;
import com.yoevent.event_service.infrastructure.web.dto.SessionResponse;
import com.yoevent.event_service.infrastructure.persistence.entity.Session;


public class SessionMapper {

    public static SessionResponse toDto(Session entity) {
        if (entity == null) return null;
        SessionResponse dto = new SessionResponse();
        dto.setSessionId(entity.getSessionId());
        dto.setEventId(entity.getEvent() != null ? entity.getEvent().getEventId() : null);
        dto.setTrackId(entity.getTrack() != null ? entity.getTrack().getTrackId() : null);
        dto.setTitle(entity.getTitle());
        dto.setDescription(entity.getDescription());
        dto.setType(entity.getType());
        dto.setStartTime(entity.getStartTime());
        dto.setEndTime(entity.getEndTime());
        dto.setMaxCapacity(entity.getMaxCapacity());
        dto.setIsRecorded(entity.getIsRecorded());
        dto.setRecordingUrl(entity.getRecordingUrl());
        dto.setLocationId(entity.getLocationId());
        dto.setTenantId(entity.getTenantId());
        return dto;
    }

    public static Session toEntity(SessionRequest request) {
        if (request == null) return null;
        Session entity = new Session();
        if (request.getEventId() != null) {
            com.yoevent.event_service.infrastructure.persistence.entity.Event related = new com.yoevent.event_service.infrastructure.persistence.entity.Event();
            related.setEventId(request.getEventId());
            entity.setEvent(related);
        }
        if (request.getTrackId() != null) {
            com.yoevent.event_service.infrastructure.persistence.entity.Track related = new com.yoevent.event_service.infrastructure.persistence.entity.Track();
            related.setTrackId(request.getTrackId());
            entity.setTrack(related);
        }
        entity.setTitle(request.getTitle());
        entity.setDescription(request.getDescription());
        entity.setType(request.getType());
        entity.setStartTime(request.getStartTime());
        entity.setEndTime(request.getEndTime());
        entity.setMaxCapacity(request.getMaxCapacity());
        entity.setIsRecorded(request.getIsRecorded());
        entity.setRecordingUrl(request.getRecordingUrl());
        entity.setLocationId(request.getLocationId());
        return entity;
    }
}