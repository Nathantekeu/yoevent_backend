package com.yoevent.event_service.infrastructure.persistence.mapper;

import com.yoevent.event_service.domain.model.QaQuestion;

public final class QaQuestionEntityMapper {

    private QaQuestionEntityMapper() {
    }

    public static QaQuestion toDomain(com.yoevent.event_service.infrastructure.persistence.entity.QaQuestion e) {
        if (e == null) return null;
        return QaQuestion.builder()
                                .questionId(e.getQuestionId())
                .tenantId(e.getTenantId())
                .userId(e.getUserId())
                .questionText(e.getQuestionText())
                .isAnonymous(e.getIsAnonymous())
                .isAnswered(e.getIsAnswered())
                .answerText(e.getAnswerText())
                .upvotes(e.getUpvotes())
                .createdAt(e.getCreatedAt())
                .session(e.getSession() != null ? RelationRefs.sessionDomain(e.getSession().getSessionId()) : null)
                .locationId(e.getLocationId())
                .build();
    }

    public static com.yoevent.event_service.infrastructure.persistence.entity.QaQuestion toEntity(QaQuestion d) {
        if (d == null) return null;
        return com.yoevent.event_service.infrastructure.persistence.entity.QaQuestion.builder()
                                .questionId(d.getQuestionId())
                .tenantId(d.getTenantId())
                .userId(d.getUserId())
                .questionText(d.getQuestionText())
                .isAnonymous(d.getIsAnonymous())
                .isAnswered(d.getIsAnswered())
                .answerText(d.getAnswerText())
                .upvotes(d.getUpvotes())
                .createdAt(d.getCreatedAt())
                .session(d.getSession() != null ? RelationRefs.sessionEntity(d.getSession().getSessionId()) : null)
                .locationId(d.getLocationId())
                .build();
    }
}
