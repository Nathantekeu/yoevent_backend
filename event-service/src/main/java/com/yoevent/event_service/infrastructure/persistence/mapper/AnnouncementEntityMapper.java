package com.yoevent.event_service.infrastructure.persistence.mapper;

import com.yoevent.event_service.domain.model.Announcement;

public final class AnnouncementEntityMapper {

    private AnnouncementEntityMapper() {
    }

    public static Announcement toDomain(com.yoevent.event_service.infrastructure.persistence.entity.Announcement e) {
        if (e == null) return null;
        return Announcement.builder()
                .announcementId(e.getAnnouncementId())
                .tenantId(e.getTenantId())
                .authorId(e.getAuthorId())
                .title(e.getTitle())
                .content(e.getContent())
                .publishedAt(e.getPublishedAt())
                .isPinned(e.getIsPinned())
                .type(e.getType())
                .event(e.getEvent() != null ? RelationRefs.eventDomain(e.getEvent().getEventId()) : null)
                .build();
    }

    public static com.yoevent.event_service.infrastructure.persistence.entity.Announcement toEntity(Announcement d) {
        if (d == null) return null;
        return com.yoevent.event_service.infrastructure.persistence.entity.Announcement.builder()
                .announcementId(d.getAnnouncementId())
                .tenantId(d.getTenantId())
                .authorId(d.getAuthorId())
                .title(d.getTitle())
                .content(d.getContent())
                .publishedAt(d.getPublishedAt())
                .isPinned(d.getIsPinned())
                .type(d.getType())
                .event(d.getEvent() != null ? RelationRefs.eventEntity(d.getEvent().getEventId()) : null)
                .build();
    }
}
