package com.yoevent.event_service.infrastructure.web.mapper;

import com.yoevent.event_service.infrastructure.web.dto.AnnouncementRequest;
import com.yoevent.event_service.infrastructure.web.dto.AnnouncementResponse;
import com.yoevent.event_service.infrastructure.persistence.entity.Announcement;


public class AnnouncementMapper {

    public static AnnouncementResponse toDto(Announcement entity) {
        if (entity == null) return null;
        AnnouncementResponse dto = new AnnouncementResponse();
        dto.setAnnouncementId(entity.getAnnouncementId());
        dto.setEventId(entity.getEvent() != null ? entity.getEvent().getEventId() : null);
        dto.setSessionId(entity.getSession() != null ? entity.getSession().getSessionId() : null);
        dto.setAuthorId(entity.getAuthorId());
        dto.setTitle(entity.getTitle());
        dto.setContent(entity.getContent());
        dto.setPublishedAt(entity.getPublishedAt());
        dto.setIsPinned(entity.getIsPinned());
        dto.setType(entity.getType());
        dto.setTenantId(entity.getTenantId());
        dto.setLocationId(entity.getLocationId());
        return dto;
    }

    public static Announcement toEntity(AnnouncementRequest request) {
        if (request == null) return null;
        Announcement entity = new Announcement();
        if (request.getEventId() != null) {
            com.yoevent.event_service.infrastructure.persistence.entity.Event related = new com.yoevent.event_service.infrastructure.persistence.entity.Event();
            related.setEventId(request.getEventId());
            entity.setEvent(related);
        }
        if (request.getSessionId() != null) {
            com.yoevent.event_service.infrastructure.persistence.entity.Session related = new com.yoevent.event_service.infrastructure.persistence.entity.Session();
            related.setSessionId(request.getSessionId());
            entity.setSession(related);
        }
        entity.setAuthorId(request.getAuthorId());
        entity.setTitle(request.getTitle());
        entity.setContent(request.getContent());
        entity.setPublishedAt(request.getPublishedAt());
        entity.setIsPinned(request.getIsPinned());
        entity.setType(request.getType());
        entity.setLocationId(request.getLocationId());
        return entity;
    }
}