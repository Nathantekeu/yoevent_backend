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
        dto.setEventId(entity.getEvent() != null ? entity.getEvent().getEventId() : null);
        dto.setName(entity.getName());
        dto.setBio(entity.getBio());
        dto.setCompany(entity.getCompany());
        dto.setTitle(entity.getTitle());
        dto.setPhotoUrl(entity.getPhotoUrl() != null && !entity.getPhotoUrl().isBlank() ? entity.getPhotoUrl() : entity.getImageUrl());
        dto.setLocationId(entity.getLocationId());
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
        if (request.getEventId() != null) {
            com.yoevent.event_service.infrastructure.persistence.entity.Event related = new com.yoevent.event_service.infrastructure.persistence.entity.Event();
            related.setEventId(request.getEventId());
            entity.setEvent(related);
        }
        entity.setSpeakerId(request.getSpeakerId());
        entity.setRole(request.getRole());
        entity.setImageUrl(request.getPhotoUrl() != null ? request.getPhotoUrl() : request.getImageUrl());
        entity.setName(request.getName());
        entity.setBio(request.getBio());
        entity.setCompany(request.getCompany());
        entity.setTitle(request.getTitle());
        entity.setPhotoUrl(request.getPhotoUrl());
        entity.setLocationId(request.getLocationId());
        return entity;
    }
}