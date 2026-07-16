package com.yoevent.event_service.infrastructure.web.mapper;

import com.yoevent.event_service.infrastructure.web.dto.RoomRequest;
import com.yoevent.event_service.infrastructure.web.dto.RoomResponse;
import com.yoevent.event_service.infrastructure.persistence.entity.Room;

public class RoomMapper {

    public static RoomResponse toDto(Room entity) {
        if (entity == null) return null;
        RoomResponse dto = new RoomResponse();
        dto.setRoomId(entity.getRoomId());
        dto.setEventId(entity.getEvent() != null ? entity.getEvent().getEventId() : null);
        dto.setTenantId(entity.getTenantId());
        dto.setLocationId(entity.getLocationId());
        dto.setName(entity.getName());
        dto.setCapacity(entity.getCapacity());
        dto.setDescription(entity.getDescription());
        dto.setFloor(entity.getFloor());
        dto.setAmenities(entity.getAmenities());
        dto.setStatus(entity.getStatus());
        dto.setRoomNumber(entity.getRoomNumber());
        dto.setRoomType(entity.getRoomType());
        dto.setAccessibilityFeatures(entity.getAccessibilityFeatures());
        dto.setAssignedSessionId(entity.getAssignedSession() != null ? entity.getAssignedSession().getSessionId() : null);
        dto.setRoomManagerId(entity.getRoomManager() != null ? entity.getRoomManager().getId() : null);
        return dto;
    }

    public static Room toEntity(RoomRequest request) {
        if (request == null) return null;
        Room entity = new Room();
        if (request.getEventId() != null) {
            com.yoevent.event_service.infrastructure.persistence.entity.Event related = new com.yoevent.event_service.infrastructure.persistence.entity.Event();
            related.setEventId(request.getEventId());
            entity.setEvent(related);
        }
        entity.setTenantId(request.getTenantId());
        entity.setLocationId(request.getLocationId());
        entity.setName(request.getName());
        entity.setCapacity(request.getCapacity());
        entity.setDescription(request.getDescription());
        entity.setFloor(request.getFloor());
        entity.setAmenities(request.getAmenities());
        entity.setStatus(request.getStatus());
        entity.setRoomNumber(request.getRoomNumber());
        entity.setRoomType(request.getRoomType());
        entity.setAccessibilityFeatures(request.getAccessibilityFeatures());
        if (request.getAssignedSessionId() != null) {
            com.yoevent.event_service.infrastructure.persistence.entity.Session session = new com.yoevent.event_service.infrastructure.persistence.entity.Session();
            session.setSessionId(request.getAssignedSessionId());
            entity.setAssignedSession(session);
        }
        if (request.getRoomManagerId() != null) {
            com.yoevent.event_service.infrastructure.persistence.entity.Person person = new com.yoevent.event_service.infrastructure.persistence.entity.Person();
            person.setId(request.getRoomManagerId());
            entity.setRoomManager(person);
        }
        return entity;
    }
}
