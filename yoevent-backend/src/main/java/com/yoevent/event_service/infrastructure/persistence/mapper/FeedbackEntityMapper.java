package com.yoevent.event_service.infrastructure.persistence.mapper;

import com.yoevent.event_service.domain.model.Feedback;

public final class FeedbackEntityMapper {

    private FeedbackEntityMapper() {
    }

    public static Feedback toDomain(com.yoevent.event_service.infrastructure.persistence.entity.Feedback e) {
        if (e == null) return null;
        return Feedback.builder()
                                .feedbackId(e.getFeedbackId())
                .tenantId(e.getTenantId())
                .userId(e.getUserId())
                .rating(e.getRating())
                .comment(e.getComment())
                .submittedAt(e.getSubmittedAt())
                .event(e.getEvent() != null ? RelationRefs.eventDomain(e.getEvent().getEventId()) : null)
                .session(e.getSession() != null ? RelationRefs.sessionDomain(e.getSession().getSessionId()) : null)
                .locationId(e.getLocationId())
                .build();
    }

    public static com.yoevent.event_service.infrastructure.persistence.entity.Feedback toEntity(Feedback d) {
        if (d == null) return null;
        return com.yoevent.event_service.infrastructure.persistence.entity.Feedback.builder()
                                .feedbackId(d.getFeedbackId())
                .tenantId(d.getTenantId())
                .userId(d.getUserId())
                .rating(d.getRating())
                .comment(d.getComment())
                .submittedAt(d.getSubmittedAt())
                .event(d.getEvent() != null ? RelationRefs.eventEntity(d.getEvent().getEventId()) : null)
                .session(d.getSession() != null ? RelationRefs.sessionEntity(d.getSession().getSessionId()) : null)
                .locationId(d.getLocationId())
                .build();
    }
}
