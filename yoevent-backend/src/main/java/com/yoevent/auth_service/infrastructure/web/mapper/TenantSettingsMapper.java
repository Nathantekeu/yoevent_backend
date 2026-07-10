package com.yoevent.auth_service.infrastructure.web.mapper;

import com.yoevent.auth_service.domain.model.TenantSettings;
import com.yoevent.auth_service.infrastructure.web.dto.TenantSettingsRequest;
import com.yoevent.auth_service.infrastructure.web.dto.TenantSettingsResponse;


public class TenantSettingsMapper {

    public static TenantSettingsResponse toResponse(TenantSettings domain) {
        if (domain == null) return null;
        return TenantSettingsResponse.builder()
                .settingId(domain.getSettingId())
                .tenantId(domain.getTenantId())
                .theme(domain.getTheme())
                .timezone(domain.getTimezone())
                .language(domain.getLanguage())
                .currency(domain.getCurrency())
                .customDomain(domain.getCustomDomain())
                .emailSenderName(domain.getEmailSenderName())
                .notificationPrefs(domain.getNotificationPrefs())
                .primaryColor(domain.getPrimaryColor())
                .secondaryColor(domain.getSecondaryColor())
                .fontFamily(domain.getFontFamily())
                .faviconUrl(domain.getFaviconUrl())
                .accentColor(domain.getAccentColor())
                .backgroundImageUrl(domain.getBackgroundImageUrl())
                .socialLinks(domain.getSocialLinks())
                .customCss(domain.getCustomCss())
                .payoutMomoNumber(domain.getPayoutMomoNumber())
                .payoutMomoProvider(domain.getPayoutMomoProvider())
                .stripePayoutEnabled(domain.getStripePayoutEnabled())
                .build();
    }

    public static TenantSettings toDomain(TenantSettingsRequest request) {
        if (request == null) return null;
        return TenantSettings.builder()
                .tenantId(request.getTenantId())
                .theme(request.getTheme())
                .timezone(request.getTimezone())
                .language(request.getLanguage())
                .currency(request.getCurrency())
                .customDomain(request.getCustomDomain())
                .emailSenderName(request.getEmailSenderName())
                .notificationPrefs(request.getNotificationPrefs())
                .primaryColor(request.getPrimaryColor())
                .secondaryColor(request.getSecondaryColor())
                .fontFamily(request.getFontFamily())
                .faviconUrl(request.getFaviconUrl())
                .accentColor(request.getAccentColor())
                .backgroundImageUrl(request.getBackgroundImageUrl())
                .socialLinks(request.getSocialLinks())
                .customCss(request.getCustomCss())
                .payoutMomoNumber(request.getPayoutMomoNumber())
                .payoutMomoProvider(request.getPayoutMomoProvider())
                .stripePayoutEnabled(request.getStripePayoutEnabled())
                .build();
    }
}
