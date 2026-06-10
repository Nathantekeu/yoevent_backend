package com.yoevent.auth_service.domain.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TenantSettings {
    private UUID settingId;
    private UUID tenantId;
    private String theme;
    private String timezone;
    private String language;
    private String currency;
    private String customDomain;
    private String emailSenderName;
    private String notificationPrefs;
    private String primaryColor;
    private String secondaryColor;
    private String fontFamily;
    private String faviconUrl;
    // PREMIUM-only fields
    private String accentColor;
    private String backgroundImageUrl;
    private String socialLinks;
    private String customCss;
    // Payout settings fields
    private String payoutMomoNumber;
    private String payoutMomoProvider;
    private Boolean stripePayoutEnabled;
}
