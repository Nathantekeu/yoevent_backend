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
@Table(name = "volunteer_opening")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Filter(name = "tenantFilter", condition = "tenant_id = :tenant_id")
public class VolunteerOpening {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "opening_id")
    private UUID openingId;

    @Column(name = "tenant_id")
    private UUID tenantId;

    @ManyToOne
    @JoinColumn(name = "event_id")
    private Event event;

    @Column(name = "title")
    private String title;

    @Column(name = "description")
    private String description;

    @Column(name = "requirements")
    private String requirements;

    @Column(name = "application_start")
    private LocalDateTime applicationStart;

    @Column(name = "application_end")
    private LocalDateTime applicationEnd;

    @Column(name = "max_volunteers")
    private Integer maxVolunteers;

    @Column(name = "status")
    private String status;

    @Column(name = "location_id")
    private UUID locationId;
}
