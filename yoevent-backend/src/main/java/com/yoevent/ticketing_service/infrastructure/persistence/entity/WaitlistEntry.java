package com.yoevent.ticketing_service.infrastructure.persistence.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;
import java.util.UUID;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.Filter;

@Entity
@Table(name = "waitlist_entry")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Filter(name = "tenantFilter", condition = "tenant_id = :tenant_id")
public class WaitlistEntry {
    @Column(name = "tenant_id")
    private UUID tenantId;

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "waitlist_id")
    private UUID waitlistId;

    @Column(name = "event_id")
    private UUID eventId;

    @Column(name = "ticket_type_id")
    private UUID ticketTypeId;

    @Column(name = "user_id")
    private UUID userId;

    @Column(name = "email")
    private String email;

    @Column(name = "name")
    private String name;

    @Column(name = "position")
    private Integer position;

    @Column(name = "status")
    private String status;

    @Column(name = "added_at")
    private LocalDateTime addedAt;

    @Column(name = "notified_at")
    private LocalDateTime notifiedAt;

    @Column(name = "location_id")
    private UUID locationId;
}
