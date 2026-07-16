package com.yoevent.event_service.infrastructure.persistence.mapper;

import com.yoevent.event_service.domain.model.Assignment;

public final class AssignmentEntityMapper {

    private AssignmentEntityMapper() {}

    public static Assignment toDomain(com.yoevent.event_service.infrastructure.persistence.entity.Assignment entity) {
        if (entity == null) return null;
        return Assignment.builder()
                .tenantId(entity.getTenantId())
                .id(entity.getId())
                .eventParticipant(EventParticipantEntityMapper.toDomain(entity.getEventParticipant()))
                .session(RelationRefs.sessionDomain(entity.getSession() != null ? entity.getSession().getSessionId() : null))
                .location(RelationRefs.roomDomain(entity.getLocation() != null ? entity.getLocation().getRoomId() : null))
                .task(entity.getTask())
                .team(entity.getTeam())
                .supervisor(PersonEntityMapper.toDomain(entity.getSupervisor()))
                .shiftStart(entity.getShiftStart())
                .shiftEnd(entity.getShiftEnd())
                .hours(entity.getHours())
                .notes(entity.getNotes())
                .build();
    }

    public static com.yoevent.event_service.infrastructure.persistence.entity.Assignment toEntity(Assignment domain) {
        if (domain == null) return null;
        return com.yoevent.event_service.infrastructure.persistence.entity.Assignment.builder()
                .tenantId(domain.getTenantId())
                .id(domain.getId())
                .eventParticipant(EventParticipantEntityMapper.toEntity(domain.getEventParticipant()))
                .session(RelationRefs.sessionEntity(domain.getSession() != null ? domain.getSession().getSessionId() : null))
                .location(RelationRefs.roomEntity(domain.getLocation() != null ? domain.getLocation().getRoomId() : null))
                .task(domain.getTask())
                .team(domain.getTeam())
                .supervisor(PersonEntityMapper.toEntity(domain.getSupervisor()))
                .shiftStart(domain.getShiftStart())
                .shiftEnd(domain.getShiftEnd())
                .hours(domain.getHours())
                .notes(domain.getNotes())
                .build();
    }
}
