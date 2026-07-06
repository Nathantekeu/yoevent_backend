package com.yoevent.auth_service.infrastructure.persistence.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;
import java.util.UUID;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
@Entity
@Table(name = "tenant")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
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

    @Column(name = "logo_url", length = 512)
    private String logoUrl;

    @Column(name = "logo_public_id")
    private String logoPublicId;

    /** Cloudinary URL for the tenant banner/hero image */
    @Column(name = "banner_url", length = 512)
    private String bannerUrl;

    @Column(name = "banner_public_id")
    private String bannerPublicId;

    @Column(name = "owner_user_id")
    private UUID ownerUserId;

    @Column(name = "contact_email")
    private String contactEmail;

    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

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

    @Column(name = "description", length = 1024)
    private String description;

    @Column(name = "website_url")
    private String websiteUrl;

    @Column(name = "twitter_url")
    private String twitterUrl;

    @Column(name = "linkedin_url")
    private String linkedinUrl;

    @Column(name = "facebook_url")
    private String facebookUrl;

    @Column(name = "instagram_url")
    private String instagramUrl;

    @Column(name = "primary_color")
    private String primaryColor;

    @Column(name = "secondary_color")
    private String secondaryColor;

    @Column(name = "accent_color")
    private String accentColor;

    @Column(name = "attendee_count_stat")
    private Integer attendeeCountStat;

    @Column(name = "event_count_stat")
    private Integer eventCountStat;

    @Column(name = "partner_count_stat")
    private Integer partnerCountStat;

    @Column(name = "faqs_json", length = 4096)
    private String faqsJson;
}