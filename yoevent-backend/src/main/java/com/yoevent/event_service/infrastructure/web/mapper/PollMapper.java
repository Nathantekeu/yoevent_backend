package com.yoevent.event_service.infrastructure.web.mapper;

import com.yoevent.event_service.infrastructure.web.dto.PollRequest;
import com.yoevent.event_service.infrastructure.web.dto.PollResponse;
import com.yoevent.event_service.infrastructure.persistence.entity.Poll;


public class PollMapper {

    public static PollResponse toDto(Poll entity) {
        if (entity == null) return null;
        PollResponse dto = new PollResponse();
        dto.setPollId(entity.getPollId());
        dto.setEventId(entity.getEvent() != null ? entity.getEvent().getEventId() : null);
        dto.setSessionId(entity.getSession() != null ? entity.getSession().getSessionId() : null);
        dto.setQuestion(entity.getQuestion());
        dto.setOptions(entity.getOptions());
        dto.setIsActive(entity.getIsActive());
        dto.setCreatedAt(entity.getCreatedAt());
        dto.setTenantId(entity.getTenantId());
        dto.setLocationId(entity.getLocationId());
        return dto;
    }

    public static Poll toEntity(PollRequest request) {
        if (request == null) return null;
        Poll entity = new Poll();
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
        entity.setQuestion(request.getQuestion());
        entity.setOptions(request.getOptions());
        entity.setIsActive(request.getIsActive());
        entity.setLocationId(request.getLocationId());
        return entity;
    }
}