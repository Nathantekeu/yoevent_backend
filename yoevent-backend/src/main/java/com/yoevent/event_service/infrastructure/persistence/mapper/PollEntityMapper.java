package com.yoevent.event_service.infrastructure.persistence.mapper;

import com.yoevent.event_service.domain.model.Poll;

public final class PollEntityMapper {

    private PollEntityMapper() {
    }

    public static Poll toDomain(com.yoevent.event_service.infrastructure.persistence.entity.Poll e) {
        if (e == null) return null;
        return Poll.builder()
                                .pollId(e.getPollId())
                .tenantId(e.getTenantId())
                .question(e.getQuestion())
                .options(e.getOptions())
                .isActive(e.getIsActive())
                .createdAt(e.getCreatedAt())
                .event(e.getEvent() != null ? RelationRefs.eventDomain(e.getEvent().getEventId()) : null)
                .session(e.getSession() != null ? RelationRefs.sessionDomain(e.getSession().getSessionId()) : null)
                .locationId(e.getLocationId())
                .build();
    }

    public static com.yoevent.event_service.infrastructure.persistence.entity.Poll toEntity(Poll d) {
        if (d == null) return null;
        return com.yoevent.event_service.infrastructure.persistence.entity.Poll.builder()
                                .pollId(d.getPollId())
                .tenantId(d.getTenantId())
                .question(d.getQuestion())
                .options(d.getOptions())
                .isActive(d.getIsActive())
                .createdAt(d.getCreatedAt())
                .event(d.getEvent() != null ? RelationRefs.eventEntity(d.getEvent().getEventId()) : null)
                .session(d.getSession() != null ? RelationRefs.sessionEntity(d.getSession().getSessionId()) : null)
                .locationId(d.getLocationId())
                .build();
    }
}
