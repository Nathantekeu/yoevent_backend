package com.yoevent.event_service.infrastructure.web.mapper;

import com.yoevent.event_service.infrastructure.persistence.entity.Assignment;
import com.yoevent.event_service.infrastructure.web.dto.AssignmentRequest;
import com.yoevent.event_service.infrastructure.web.dto.AssignmentResponse;

public class AssignmentMapper {

    public static AssignmentResponse toDto(Assignment entity) {
        if (entity == null) return null;
        AssignmentResponse dto = new AssignmentResponse();
        dto.setId(entity.getId());
        dto.setTenantId(entity.getTenantId());
        dto.setEventParticipant(EventParticipantMapper.toDto(entity.getEventParticipant()));
        dto.setSessionId(entity.getSession() != null ? entity.getSession().getSessionId() : null);
        dto.setSessionTitle(entity.getSession() != null ? entity.getSession().getTitle() : null);
        dto.setLocationId(entity.getLocation() != null ? entity.getLocation().getRoomId() : null);
        dto.setLocationName(entity.getLocation() != null ? entity.getLocation().getName() : null);
        dto.setTask(entity.getTask());
        dto.setTeam(entity.getTeam());
        dto.setSupervisor(PersonMapper.toDto(entity.getSupervisor()));
        dto.setShiftStart(entity.getShiftStart());
        dto.setShiftEnd(entity.getShiftEnd());
        dto.setHours(entity.getHours());
        dto.setNotes(entity.getNotes());
        return dto;
    }

    public static Assignment toEntity(AssignmentRequest request) {
        if (request == null) return null;
        Assignment entity = new Assignment();
        entity.setTenantId(request.getTenantId());
        if (request.getEventParticipantId() != null) {
            com.yoevent.event_service.infrastructure.persistence.entity.EventParticipant ep = new com.yoevent.event_service.infrastructure.persistence.entity.EventParticipant();
            ep.setId(request.getEventParticipantId());
            entity.setEventParticipant(ep);
        }
        if (request.getSessionId() != null) {
            com.yoevent.event_service.infrastructure.persistence.entity.Session session = new com.yoevent.event_service.infrastructure.persistence.entity.Session();
            session.setSessionId(request.getSessionId());
            entity.setSession(session);
        }
        if (request.getLocationId() != null) {
            com.yoevent.event_service.infrastructure.persistence.entity.Room room = new com.yoevent.event_service.infrastructure.persistence.entity.Room();
            room.setRoomId(request.getLocationId());
            entity.setLocation(room);
        }
        entity.setTask(request.getTask());
        entity.setTeam(request.getTeam());
        if (request.getSupervisorId() != null) {
            com.yoevent.event_service.infrastructure.persistence.entity.Person supervisor = new com.yoevent.event_service.infrastructure.persistence.entity.Person();
            supervisor.setId(request.getSupervisorId());
            entity.setSupervisor(supervisor);
        }
        entity.setShiftStart(request.getShiftStart());
        entity.setShiftEnd(request.getShiftEnd());
        entity.setHours(request.getHours());
        entity.setNotes(request.getNotes());
        return entity;
    }
}
