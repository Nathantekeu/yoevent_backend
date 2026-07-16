package com.yoevent.event_service.infrastructure.persistence.entity;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.Filter;


@Entity
@Table(name = "event_analytics")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Filter(name = "tenantFilter", condition = "tenant_id = :tenant_id")
public class EventAnalytics {
    @Column(name = "tenant_id")
    private UUID tenantId;


    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "analytics_id")
    private UUID analyticsId;

    @ManyToOne
    @JoinColumn(name = "event_id")
    private Event event;

    @Column(name = "total_registrations")
    private Integer totalRegistrations;

    @Column(name = "total_check_ins")
    private Integer totalCheckIns;

    @Column(name = "total_revenue")
    private BigDecimal totalRevenue;

    @Column(name = "page_views")
    private Integer pageViews;

    @Column(name = "registered_count")
    private Integer registeredCount;

    @Column(name = "average_rating")
    private BigDecimal averageRating;

    @Column(name = "record_date")
    private LocalDate recordDate;

    @Column(name = "location_id")
    private UUID locationId;
}