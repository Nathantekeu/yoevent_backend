package com.yoevent.event_service.infrastructure.web.mapper;

import com.yoevent.event_service.infrastructure.web.dto.SessionSpeakerRequest;
import com.yoevent.event_service.infrastructure.web.dto.SessionSpeakerResponse;
import com.yoevent.event_service.infrastructure.persistence.entity.SessionSpeaker;


public class SessionSpeakerMapper {

    public static SessionSpeakerResponse toDto(SessionSpeaker entity) {
        if (entity == null) return null;
        SessionSpeakerResponse dto = new SessionSpeakerResponse();
        dto.setId(entity.getId());
        dto.setSessionId(entity.getSession() != null ? entity.getSession().getSessionId() : null);
        dto.setSpeakerId(entity.getSpeakerId());
        dto.setRole(entity.getRole());
        dto.setImageUrl(entity.getImageUrl());
        return dto;
    }

    public static SessionSpeaker toEntity(SessionSpeakerRequest request) {
        if (request == null) return null;
        SessionSpeaker entity = new SessionSpeaker();
        if (request.getSessionId() != null) {
            com.yoevent.event_service.infrastructure.persistence.entity.Session related = new com.yoevent.event_service.infrastructure.persistence.entity.Session();
            related.setSessionId(request.getSessionId());
            entity.setSession(related);
        }
        entity.setSpeakerId(request.getSpeakerId());
        entity.setRole(request.getRole());
        entity.setImageUrl(request.getImageUrl());
        return entity;
    }
}