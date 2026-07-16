package com.yoevent.event_service.infrastructure.web.mapper;

import com.yoevent.event_service.infrastructure.web.dto.QaQuestionRequest;
import com.yoevent.event_service.infrastructure.web.dto.QaQuestionResponse;
import com.yoevent.event_service.infrastructure.persistence.entity.QaQuestion;


public class QaQuestionMapper {

    public static QaQuestionResponse toDto(QaQuestion entity) {
        if (entity == null) return null;
        QaQuestionResponse dto = new QaQuestionResponse();
        dto.setQuestionId(entity.getQuestionId());
        dto.setSessionId(entity.getSession() != null ? entity.getSession().getSessionId() : null);
        dto.setUserId(entity.getUserId());
        dto.setQuestionText(entity.getQuestionText());
        dto.setIsAnonymous(entity.getIsAnonymous());
        dto.setIsAnswered(entity.getIsAnswered());
        dto.setAnswerText(entity.getAnswerText());
        dto.setUpvotes(entity.getUpvotes());
        dto.setCreatedAt(entity.getCreatedAt());
        dto.setTenantId(entity.getTenantId());
        dto.setLocationId(entity.getLocationId());
        return dto;
    }

    public static QaQuestion toEntity(QaQuestionRequest request) {
        if (request == null) return null;
        QaQuestion entity = new QaQuestion();
        if (request.getSessionId() != null) {
            com.yoevent.event_service.infrastructure.persistence.entity.Session related = new com.yoevent.event_service.infrastructure.persistence.entity.Session();
            related.setSessionId(request.getSessionId());
            entity.setSession(related);
        }
        entity.setUserId(request.getUserId());
        entity.setQuestionText(request.getQuestionText());
        entity.setIsAnonymous(request.getIsAnonymous());
        entity.setIsAnswered(request.getIsAnswered());
        entity.setAnswerText(request.getAnswerText());
        entity.setUpvotes(request.getUpvotes());
        entity.setLocationId(request.getLocationId());
        return entity;
    }
}