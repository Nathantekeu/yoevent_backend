package com.yoevent.auth_service.infrastructure.persistence.entity;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.Filter;


@Entity
@Table(name = "subscription_plan")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Filter(name = "tenantFilter", condition = "(tenant_id = :tenant_id OR tenant_id IS NULL)")
public class SubscriptionPlan {
    @Column(name = "tenant_id")
    private UUID tenantId;


    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "plan_id")
    private UUID planId;

    @Column(name = "name")
    private String name;

    @Column(name = "price")
    private BigDecimal price;

    @Column(name = "billing_cycle")
    private String billingCycle;

    @Column(name = "max_events")
    private Integer maxEvents;

    @Column(name = "max_users")
    private Integer maxUsers;

    @Column(name = "max_attendees_per_event")
    private Integer maxAttendeesPerEvent;

    @Column(name = "features_enabled")
    private String featuresEnabled;

    @Column(name = "created_at")
    private LocalDateTime createdAt;

    @Column(name = "description")
    private String description;

    @Column(name = "currency")
    private String currency;

    @Column(name = "status")
    private String status;
}