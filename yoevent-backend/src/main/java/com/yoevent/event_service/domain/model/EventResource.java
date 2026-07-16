package com.yoevent.event_service.domain.model;

import java.util.UUID;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class EventResource {
    private UUID tenantId;
    private UUID resourceId;
    private Event event;
    private String name;
    private String type;
    private String description;
    private Integer quantity;
    private String location;
    private String status;
    private UUID locationId;
    private String category;
    private Integer quantityAvailable;
    private Integer quantityReserved;
    private Integer quantityRemaining;
    private String unit;
    private String condition;
    private Room assignedRoom;
    private Person assignedTo;
    private java.time.LocalDate purchaseDate;
    private java.math.BigDecimal purchaseCost;
    private String supplier;
    private java.time.LocalDate warrantyExpiry;
    private java.time.LocalDate lastMaintenance;
    private java.time.LocalDate nextMaintenance;
    private String barcode;
    private String image;
    private String notes;
    private java.time.LocalDateTime createdAt;
    private java.time.LocalDateTime updatedAt;
}
