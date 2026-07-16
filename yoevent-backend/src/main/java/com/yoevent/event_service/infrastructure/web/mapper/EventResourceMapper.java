package com.yoevent.event_service.infrastructure.web.mapper;

import com.yoevent.event_service.infrastructure.web.dto.EventResourceRequest;
import com.yoevent.event_service.infrastructure.web.dto.EventResourceResponse;
import com.yoevent.event_service.infrastructure.persistence.entity.EventResource;

public class EventResourceMapper {

    public static EventResourceResponse toDto(EventResource entity) {
        if (entity == null) return null;
        EventResourceResponse dto = new EventResourceResponse();
        dto.setResourceId(entity.getResourceId());
        dto.setEventId(entity.getEvent() != null ? entity.getEvent().getEventId() : null);
        dto.setTenantId(entity.getTenantId());
        dto.setName(entity.getName());
        dto.setType(entity.getType());
        dto.setDescription(entity.getDescription());
        dto.setQuantity(entity.getQuantity());
        dto.setLocation(entity.getLocation());
        dto.setStatus(entity.getStatus());
        dto.setLocationId(entity.getLocationId());
        dto.setCategory(entity.getCategory());
        dto.setQuantityAvailable(entity.getQuantityAvailable());
        dto.setQuantityReserved(entity.getQuantityReserved());
        dto.setQuantityRemaining(entity.getQuantityRemaining());
        dto.setUnit(entity.getUnit());
        dto.setCondition(entity.getCondition());
        dto.setAssignedRoomId(entity.getAssignedRoom() != null ? entity.getAssignedRoom().getRoomId() : null);
        dto.setAssignedToStaffId(entity.getAssignedTo() != null ? entity.getAssignedTo().getId() : null);
        dto.setPurchaseDate(entity.getPurchaseDate());
        dto.setPurchaseCost(entity.getPurchaseCost());
        dto.setSupplier(entity.getSupplier());
        dto.setWarrantyExpiry(entity.getWarrantyExpiry());
        dto.setLastMaintenance(entity.getLastMaintenance());
        dto.setNextMaintenance(entity.getNextMaintenance());
        dto.setBarcode(entity.getBarcode());
        dto.setImage(entity.getImage());
        dto.setNotes(entity.getNotes());
        dto.setCreatedAt(entity.getCreatedAt());
        dto.setUpdatedAt(entity.getUpdatedAt());
        return dto;
    }

    public static EventResource toEntity(EventResourceRequest request) {
        if (request == null) return null;
        EventResource entity = new EventResource();
        if (request.getEventId() != null) {
            com.yoevent.event_service.infrastructure.persistence.entity.Event related = new com.yoevent.event_service.infrastructure.persistence.entity.Event();
            related.setEventId(request.getEventId());
            entity.setEvent(related);
        }
        entity.setTenantId(request.getTenantId());
        entity.setName(request.getName());
        entity.setType(request.getType());
        entity.setDescription(request.getDescription());
        entity.setQuantity(request.getQuantity());
        entity.setLocation(request.getLocation());
        entity.setStatus(request.getStatus());
        entity.setLocationId(request.getLocationId());
        entity.setCategory(request.getCategory());
        entity.setQuantityAvailable(request.getQuantityAvailable());
        entity.setQuantityReserved(request.getQuantityReserved());
        entity.setQuantityRemaining(request.getQuantityRemaining());
        entity.setUnit(request.getUnit());
        entity.setCondition(request.getCondition());
        if (request.getAssignedRoomId() != null) {
            com.yoevent.event_service.infrastructure.persistence.entity.Room room = new com.yoevent.event_service.infrastructure.persistence.entity.Room();
            room.setRoomId(request.getAssignedRoomId());
            entity.setAssignedRoom(room);
        }
        if (request.getAssignedToStaffId() != null) {
            com.yoevent.event_service.infrastructure.persistence.entity.Person person = new com.yoevent.event_service.infrastructure.persistence.entity.Person();
            person.setId(request.getAssignedToStaffId());
            entity.setAssignedTo(person);
        }
        entity.setPurchaseDate(request.getPurchaseDate());
        entity.setPurchaseCost(request.getPurchaseCost());
        entity.setSupplier(request.getSupplier());
        entity.setWarrantyExpiry(request.getWarrantyExpiry());
        entity.setLastMaintenance(request.getLastMaintenance());
        entity.setNextMaintenance(request.getNextMaintenance());
        entity.setBarcode(request.getBarcode());
        entity.setImage(request.getImage());
        entity.setNotes(request.getNotes());
        entity.setCreatedAt(request.getCreatedAt());
        entity.setUpdatedAt(request.getUpdatedAt());
        return entity;
    }
}
