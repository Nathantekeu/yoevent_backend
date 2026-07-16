package com.yoevent.event_service.infrastructure.web.mapper;

import com.yoevent.event_service.infrastructure.web.dto.FeedbackRequest;
import com.yoevent.event_service.infrastructure.web.dto.FeedbackResponse;
import com.yoevent.event_service.infrastructure.persistence.entity.Feedback;


public class FeedbackMapper {

    public static FeedbackResponse toDto(Feedback entity) {
        if (entity == null) return null;
        FeedbackResponse dto = new FeedbackResponse();
        dto.setFeedbackId(entity.getFeedbackId());
        dto.setEventId(entity.getEvent() != null ? entity.getEvent().getEventId() : null);
        dto.setSessionId(entity.getSession() != null ? entity.getSession().getSessionId() : null);
        dto.setUserId(entity.getUserId());
        dto.setRating(entity.getRating());
        dto.setComment(entity.getComment());
        dto.setSubmittedAt(entity.getSubmittedAt());
        dto.setTenantId(entity.getTenantId());
        dto.setLocationId(entity.getLocationId());
        return dto;
    }

    public static Feedback toEntity(FeedbackRequest request) {
        if (request == null) return null;
        Feedback entity = new Feedback();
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
        entity.setUserId(request.getUserId());
        entity.setRating(request.getRating());
        entity.setComment(request.getComment());
        entity.setSubmittedAt(request.getSubmittedAt());
        entity.setLocationId(request.getLocationId());
        return entity;
    }
}