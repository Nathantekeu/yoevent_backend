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
        return entity;
    }
}
