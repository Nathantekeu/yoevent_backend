package com.yoevent.auth_service.infrastructure.persistence.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;
import java.util.UUID;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.Filter;


@Entity
@Table(name = "tenant")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Filter(name = "tenantFilter", condition = "tenant_id = :tenant_id")
public class Tenant {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "tenant_id")
    private UUID tenantId;

    @ManyToOne
    @JoinColumn(name = "platform_id")
    private Platform platform;

    @ManyToOne
    @JoinColumn(name = "plan_id")
    private SubscriptionPlan subscriptionPlan;

    @Column(name = "name")
    private String name;

    @Column(name = "slug", unique = true)
    private String slug;

    /** Cloudinary URL for the tenant logo */
    @Column(name = "logo")
    private String logo;

    /** Cloudinary URL for the tenant banner/hero image */
    @Column(name = "banner_url")
    private String bannerUrl;

    @Column(name = "industry_type")
    private String industryType;

    /** INDIVIDUAL or ORGANIZATION */
    @Column(name = "type")
    private String type;

    @Column(name = "status")
    private String status;

    /** Stripe Express Connected Account ID (acct_...) set after the organiser completes onboarding. */
    @Column(name = "stripe_account_id")
    private String stripeAccountId;

    /** True once Stripe confirms charges_enabled on the account. */
    @Column(name = "stripe_onboarding_complete")
    private Boolean stripeOnboardingComplete;

    @Column(name = "created_at")
    private LocalDateTime createdAt;
}