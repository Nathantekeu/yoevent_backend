package com.yoevent.event_service.infrastructure.persistence.mapper;

import com.yoevent.event_service.domain.model.EventResource;

public final class EventResourceEntityMapper {

    private EventResourceEntityMapper() {
    }

    public static EventResource toDomain(com.yoevent.event_service.infrastructure.persistence.entity.EventResource e) {
        if (e == null) return null;
        return EventResource.builder()
                .resourceId(e.getResourceId())
                .tenantId(e.getTenantId())
                .name(e.getName())
                .type(e.getType())
                .description(e.getDescription())
                .quantity(e.getQuantity())
                .location(e.getLocation())
                .status(e.getStatus())
                .event(e.getEvent() != null ? RelationRefs.eventDomain(e.getEvent().getEventId()) : null)
                .locationId(e.getLocationId())
                .category(e.getCategory())
                .quantityAvailable(e.getQuantityAvailable())
                .quantityReserved(e.getQuantityReserved())
                .quantityRemaining(e.getQuantityRemaining())
                .unit(e.getUnit())
                .condition(e.getCondition())
                .assignedRoom(e.getAssignedRoom() != null ? RelationRefs.roomDomain(e.getAssignedRoom().getRoomId()) : null)
                .assignedTo(e.getAssignedTo() != null ? RelationRefs.personDomain(e.getAssignedTo().getId()) : null)
                .purchaseDate(e.getPurchaseDate())
                .purchaseCost(e.getPurchaseCost())
                .supplier(e.getSupplier())
                .warrantyExpiry(e.getWarrantyExpiry())
                .lastMaintenance(e.getLastMaintenance())
                .nextMaintenance(e.getNextMaintenance())
                .barcode(e.getBarcode())
                .image(e.getImage())
                .notes(e.getNotes())
                .createdAt(e.getCreatedAt())
                .updatedAt(e.getUpdatedAt())
                .build();
    }

    public static com.yoevent.event_service.infrastructure.persistence.entity.EventResource toEntity(EventResource d) {
        if (d == null) return null;
        return com.yoevent.event_service.infrastructure.persistence.entity.EventResource.builder()
                .resourceId(d.getResourceId())
                .tenantId(d.getTenantId())
                .name(d.getName())
                .type(d.getType())
                .description(d.getDescription())
                .quantity(d.getQuantity())
                .location(d.getLocation())
                .status(d.getStatus())
                .event(d.getEvent() != null ? RelationRefs.eventEntity(d.getEvent().getEventId()) : null)
                .locationId(d.getLocationId())
                .category(d.getCategory())
                .quantityAvailable(d.getQuantityAvailable())
                .quantityReserved(d.getQuantityReserved())
                .quantityRemaining(d.getQuantityRemaining())
                .unit(d.getUnit())
                .condition(d.getCondition())
                .assignedRoom(d.getAssignedRoom() != null ? RelationRefs.roomEntity(d.getAssignedRoom().getRoomId()) : null)
                .assignedTo(d.getAssignedTo() != null ? RelationRefs.personEntity(d.getAssignedTo().getId()) : null)
                .purchaseDate(d.getPurchaseDate())
                .purchaseCost(d.getPurchaseCost())
                .supplier(d.getSupplier())
                .warrantyExpiry(d.getWarrantyExpiry())
                .lastMaintenance(d.getLastMaintenance())
                .nextMaintenance(d.getNextMaintenance())
                .barcode(d.getBarcode())
                .image(d.getImage())
                .notes(d.getNotes())
                .createdAt(d.getCreatedAt())
                .updatedAt(d.getUpdatedAt())
                .build();
    }
}
