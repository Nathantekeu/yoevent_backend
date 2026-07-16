package com.yoevent.event_service.infrastructure.web.mapper;

import com.yoevent.event_service.infrastructure.persistence.entity.EventParticipant;
import com.yoevent.event_service.infrastructure.web.dto.EventParticipantRequest;
import com.yoevent.event_service.infrastructure.web.dto.EventParticipantResponse;

public class EventParticipantMapper {

    public static EventParticipantResponse toDto(EventParticipant entity) {
        if (entity == null) return null;
        EventParticipantResponse dto = new EventParticipantResponse();
        dto.setId(entity.getId());
        dto.setTenantId(entity.getTenantId());
        dto.setEventId(entity.getEvent() != null ? entity.getEvent().getEventId() : null);
        dto.setPerson(PersonMapper.toDto(entity.getPerson()));
        dto.setRole(RoleMapper.toDto(entity.getRole()));
        dto.setStatus(entity.getStatus());
        dto.setBadgeId(entity.getBadgeId());
        dto.setCheckInTime(entity.getCheckInTime());
        dto.setCheckOutTime(entity.getCheckOutTime());
        dto.setNotes(entity.getNotes());
        dto.setAvailability(entity.getAvailability());
        return dto;
    }

    public static EventParticipant toEntity(EventParticipantRequest request) {
        if (request == null) return null;
        EventParticipant entity = new EventParticipant();
        entity.setTenantId(request.getTenantId());
        if (request.getEventId() != null) {
            com.yoevent.event_service.infrastructure.persistence.entity.Event event = new com.yoevent.event_service.infrastructure.persistence.entity.Event();
            event.setEventId(request.getEventId());
            entity.setEvent(event);
        }
        if (request.getPersonId() != null) {
            com.yoevent.event_service.infrastructure.persistence.entity.Person person = new com.yoevent.event_service.infrastructure.persistence.entity.Person();
            person.setId(request.getPersonId());
            entity.setPerson(person);
        }
        if (request.getRoleId() != null) {
            com.yoevent.event_service.infrastructure.persistence.entity.Role role = new com.yoevent.event_service.infrastructure.persistence.entity.Role();
            role.setId(request.getRoleId());
            entity.setRole(role);
        }
        entity.setStatus(request.getStatus());
        entity.setBadgeId(request.getBadgeId());
        entity.setCheckInTime(request.getCheckInTime());
        entity.setCheckOutTime(request.getCheckOutTime());
        entity.setNotes(request.getNotes());
        entity.setAvailability(request.getAvailability());
        return entity;
    }
}
