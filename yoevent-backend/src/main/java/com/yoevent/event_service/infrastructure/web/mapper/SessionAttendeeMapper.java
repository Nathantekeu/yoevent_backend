package com.yoevent.event_service.infrastructure.web.mapper;

import com.yoevent.event_service.infrastructure.web.dto.SessionAttendeeRequest;
import com.yoevent.event_service.infrastructure.web.dto.SessionAttendeeResponse;
import com.yoevent.event_service.infrastructure.persistence.entity.SessionAttendee;


public class SessionAttendeeMapper {

    public static SessionAttendeeResponse toDto(SessionAttendee entity) {
        if (entity == null) return null;
        SessionAttendeeResponse dto = new SessionAttendeeResponse();
        dto.setId(entity.getId());
        dto.setSessionId(entity.getSession() != null ? entity.getSession().getSessionId() : null);
        dto.setRegistrationId(entity.getRegistrationId());
        dto.setCheckedIn(entity.getCheckedIn());
        return dto;
    }

    public static SessionAttendee toEntity(SessionAttendeeRequest request) {
        if (request == null) return null;
        SessionAttendee entity = new SessionAttendee();
        if (request.getSessionId() != null) {
            com.yoevent.event_service.infrastructure.persistence.entity.Session related = new com.yoevent.event_service.infrastructure.persistence.entity.Session();
            related.setSessionId(request.getSessionId());
            entity.setSession(related);
        }
        entity.setRegistrationId(request.getRegistrationId());
        entity.setCheckedIn(request.getCheckedIn());
        return entity;
    }
}