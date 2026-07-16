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
@Table(name = "certificate")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Filter(name = "tenantFilter", condition = "tenant_id = :tenant_id")
public class Certificate {
    @Column(name = "tenant_id")
    private UUID tenantId;

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "certificate_id")
    private UUID certificateId;

    @ManyToOne
    @JoinColumn(name = "event_id")
    private Event event;

    @Column(name = "attendee_id")
    private UUID attendeeId;

    @Column(name = "attendee_name")
    private String attendeeName;

    @Column(name = "attendee_email")
    private String attendeeEmail;

    @Column(name = "issued_at")
    private LocalDateTime issuedAt;

    @Column(name = "certificate_code", unique = true)
    private String certificateCode;

    @Column(name = "template_url")
    private String templateUrl;

    @Column(name = "status")
    private String status;

    @Column(name = "location_id")
    private UUID locationId;
}
