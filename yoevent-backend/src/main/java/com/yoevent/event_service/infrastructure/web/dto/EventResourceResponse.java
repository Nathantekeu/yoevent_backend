package com.yoevent.event_service.infrastructure.web.dto;

import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import lombok.Builder;
import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class EventResourceResponse {
    private UUID resourceId;
    private UUID eventId;
    private UUID tenantId;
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
    private UUID assignedRoomId;
    private UUID assignedToStaffId;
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
