package com.yoevent.event_service.infrastructure.persistence.mapper;

import com.yoevent.event_service.domain.model.SessionAttendee;

public final class SessionAttendeeEntityMapper {

    private SessionAttendeeEntityMapper() {
    }

    public static SessionAttendee toDomain(com.yoevent.event_service.infrastructure.persistence.entity.SessionAttendee e) {
        if (e == null) return null;
        return SessionAttendee.builder()
                                .id(e.getId())
                .tenantId(e.getTenantId())
                .registrationId(e.getRegistrationId())
                .checkedIn(e.getCheckedIn())
                .session(e.getSession() != null ? RelationRefs.sessionDomain(e.getSession().getSessionId()) : null)
                .build();
    }

    public static com.yoevent.event_service.infrastructure.persistence.entity.SessionAttendee toEntity(SessionAttendee d) {
        if (d == null) return null;
        return com.yoevent.event_service.infrastructure.persistence.entity.SessionAttendee.builder()
                                .id(d.getId())
                .tenantId(d.getTenantId())
                .registrationId(d.getRegistrationId())
                .checkedIn(d.getCheckedIn())
                .session(d.getSession() != null ? RelationRefs.sessionEntity(d.getSession().getSessionId()) : null)
                .build();
    }
}
