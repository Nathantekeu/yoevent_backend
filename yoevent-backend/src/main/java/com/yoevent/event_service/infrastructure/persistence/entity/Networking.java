package com.yoevent.event_service.infrastructure.persistence.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;
import java.util.UUID;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.Filter;


@Entity
@Table(name = "networking")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Filter(name = "tenantFilter", condition = "tenant_id = :tenant_id")
public class Networking {
    @Column(name = "tenant_id")
    private UUID tenantId;


    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "connection_id")
    private UUID connectionId;

    @ManyToOne
    @JoinColumn(name = "event_id")
    private Event event;

    @Column(name = "user_id1")
    private UUID userId1;

    @Column(name = "user_id2")
    private UUID userId2;

    @Column(name = "status")
    private String status;

    @Column(name = "connected_at")
    private LocalDateTime connectedAt;

    @Column(name = "name")
    private String name;

    @Column(name = "email")
    private String email;

    @Column(name = "phone")
    private String phone;

    @Column(name = "role")
    private String role;

    @Column(name = "skills")
    private String skills;

    @Column(name = "availability")
    private String availability;

    @Column(name = "photo_url")
    private String photoUrl;

    @Column(name = "location_id")
    private UUID locationId;
}