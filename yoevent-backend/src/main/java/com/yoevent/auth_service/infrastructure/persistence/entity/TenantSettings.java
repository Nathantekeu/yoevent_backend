package com.yoevent.auth_service.infrastructure.persistence.entity;

import jakarta.persistence.*;
import java.util.UUID;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.Filter;


@Entity
@Table(name = "tenant_settings")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Filter(name = "tenantFilter", condition = "tenant_id = :tenant_id")
public class TenantSettings {
    @Column(name = "tenant_id", insertable = false, updatable = false)
    private UUID tenantId;


    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "setting_id")
    private UUID settingId;

    @ManyToOne
    @JoinColumn(name = "tenant_id")
    private Tenant tenant;

    @Column(name = "theme")
    private String theme;

    @Column(name = "timezone")
    private String timezone;

    @Column(name = "language")
    private String language;

    @Column(name = "currency")
    private String currency;

    @Column(name = "custom_domain")
    private String customDomain;

    @Column(name = "email_sender_name")
    private String emailSenderName;

    @Column(name = "notification_prefs")
    private String notificationPrefs;

    @Column(name = "primary_color")
    private String primaryColor;

    @Column(name = "secondary_color")
    private String secondaryColor;

    @Column(name = "font_family")
    private String fontFamily;

    @Column(name = "favicon_url")
    private String faviconUrl;

    @Column(name = "accent_color")
    private String accentColor;

    @Column(name = "background_image_url")
    private String backgroundImageUrl;

    @Column(name = "social_links", columnDefinition = "TEXT")
    private String socialLinks;

    @Column(name = "custom_css", columnDefinition = "TEXT")
    private String customCss;

    @Column(name = "payout_momo_number")
    private String payoutMomoNumber;

    @Column(name = "payout_momo_provider")
    private String payoutMomoProvider;

    @Column(name = "stripe_payout_enabled")
    private Boolean stripePayoutEnabled;

    @Column(name = "updated_at")
    private java.time.LocalDateTime updatedAt;
}