package com.yoevent.event_service.infrastructure.persistence.entity;

import jakarta.persistence.*;
import java.util.UUID;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.Filter;

@Entity
@Table(name = "room")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Filter(name = "tenantFilter", condition = "tenant_id = :tenant_id")
public class Room {
    @Column(name = "tenant_id")
    private UUID tenantId;

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "room_id")
    private UUID roomId;

    @Column(name = "location_id")
    private UUID locationId;

    @ManyToOne
    @JoinColumn(name = "event_id")
    private Event event;

    @Column(name = "name")
    private String name;

    @Column(name = "capacity")
    private Integer capacity;

    @Column(name = "description")
    private String description;

    @Column(name = "floor")
    private String floor;

    @Column(name = "amenities", columnDefinition = "TEXT")
    private String amenities;

    @Column(name = "status")
    private String status;

    @Column(name = "room_number")
    private String roomNumber;

    @Column(name = "room_type")
    private String roomType;

    @Column(name = "accessibility_features")
    private String accessibilityFeatures;

    @ManyToOne
    @JoinColumn(name = "assigned_session_id")
    private Session assignedSession;

    @ManyToOne
    @JoinColumn(name = "room_manager_id")
    private Person roomManager;
}
