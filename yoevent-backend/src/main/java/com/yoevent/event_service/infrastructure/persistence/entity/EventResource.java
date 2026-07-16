package com.yoevent.event_service.infrastructure.persistence.entity;

import jakarta.persistence.*;
import java.util.UUID;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.Filter;

@Entity
@Table(name = "event_resource")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Filter(name = "tenantFilter", condition = "tenant_id = :tenant_id")
public class EventResource {
    @Column(name = "tenant_id")
    private UUID tenantId;

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "resource_id")
    private UUID resourceId;

    @ManyToOne
    @JoinColumn(name = "event_id")
    private Event event;

    @Column(name = "name")
    private String name;

    @Column(name = "type")
    private String type;

    @Column(name = "description")
    private String description;

    @Column(name = "quantity")
    private Integer quantity;

    @Column(name = "location")
    private String location;

    @Column(name = "status")
    private String status;

    @Column(name = "location_id")
    private UUID locationId;

    @Column(name = "category")
    private String category;

    @Column(name = "quantity_available")
    private Integer quantityAvailable;

    @Column(name = "quantity_reserved")
    private Integer quantityReserved;

    @Column(name = "quantity_remaining")
    private Integer quantityRemaining;

    @Column(name = "unit")
    private String unit;

    @Column(name = "condition")
    private String condition;

    @ManyToOne
    @JoinColumn(name = "assigned_room_id")
    private Room assignedRoom;

    @ManyToOne
    @JoinColumn(name = "assigned_to")
    private Person assignedTo;

    @Column(name = "purchase_date")
    private java.time.LocalDate purchaseDate;

    @Column(name = "purchase_cost")
    private java.math.BigDecimal purchaseCost;

    @Column(name = "supplier")
    private String supplier;

    @Column(name = "warranty_expiry")
    private java.time.LocalDate warrantyExpiry;

    @Column(name = "last_maintenance")
    private java.time.LocalDate lastMaintenance;

    @Column(name = "next_maintenance")
    private java.time.LocalDate nextMaintenance;

    @Column(name = "barcode")
    private String barcode;

    @Column(name = "image")
    private String image;

    @Column(name = "notes", columnDefinition = "TEXT")
    private String notes;

    @Column(name = "created_at")
    private java.time.LocalDateTime createdAt;

    @Column(name = "updated_at")
    private java.time.LocalDateTime updatedAt;

    @PrePersist
    protected void onCreate() {
        createdAt = java.time.LocalDateTime.now();
        updatedAt = java.time.LocalDateTime.now();
    }

    @PreUpdate
    protected void onUpdate() {
        updatedAt = java.time.LocalDateTime.now();
    }
}
