package com.yoevent.event_service.infrastructure.persistence.mapper;

import com.yoevent.event_service.domain.model.SessionSpeaker;

public final class SessionSpeakerEntityMapper {

    private SessionSpeakerEntityMapper() {
    }

    public static SessionSpeaker toDomain(com.yoevent.event_service.infrastructure.persistence.entity.SessionSpeaker e) {
        if (e == null) return null;
        return SessionSpeaker.builder()
                                .id(e.getId())
                .tenantId(e.getTenantId())
                .speakerId(e.getSpeakerId())
                .role(e.getRole())
                .imageUrl(e.getImageUrl())
                .session(e.getSession() != null ? RelationRefs.sessionDomain(e.getSession().getSessionId()) : null)
                .build();
    }

    public static com.yoevent.event_service.infrastructure.persistence.entity.SessionSpeaker toEntity(SessionSpeaker d) {
        if (d == null) return null;
        return com.yoevent.event_service.infrastructure.persistence.entity.SessionSpeaker.builder()
                                .id(d.getId())
                .tenantId(d.getTenantId())
                .speakerId(d.getSpeakerId())
                .role(d.getRole())
                .imageUrl(d.getImageUrl())
                .session(d.getSession() != null ? RelationRefs.sessionEntity(d.getSession().getSessionId()) : null)
                .build();
    }
}
