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
        dto.setAuthorId(entity.getAuthorId());
        dto.setTitle(entity.getTitle());
        dto.setContent(entity.getContent());
        dto.setPublishedAt(entity.getPublishedAt());
        dto.setIsPinned(entity.getIsPinned());
        dto.setType(entity.getType());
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
        entity.setAuthorId(request.getAuthorId());
        entity.setTitle(request.getTitle());
        entity.setContent(request.getContent());
        entity.setPublishedAt(request.getPublishedAt());
        entity.setIsPinned(request.getIsPinned());
        entity.setType(request.getType());
        return entity;
    }
}