package com.yoevent.auth_service.infrastructure.persistence.adapter;

import com.yoevent.auth_service.domain.model.TenantSettings;
import com.yoevent.auth_service.domain.port.out.TenantSettingsRepositoryPort;
import com.yoevent.auth_service.infrastructure.persistence.entity.Tenant;
import com.yoevent.auth_service.infrastructure.persistence.repository.TenantSettingsRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;

@Component
@RequiredArgsConstructor
public class JpaTenantSettingsRepositoryAdapter implements TenantSettingsRepositoryPort {

    private final TenantSettingsRepository repository;

    @Override
    public Optional<TenantSettings> findById(UUID id) {
        return repository.findById(id).map(this::toDomain);
    }

    @Override
    public Optional<TenantSettings> findByCustomDomain(String customDomain) {
        return repository.findByCustomDomain(customDomain).map(this::toDomain);
    }

    @Override
    public Optional<TenantSettings> findByTenantId(UUID tenantId) {
        return repository.findByTenant_TenantId(tenantId).map(this::toDomain);
    }

    @Override
    public boolean existsById(UUID id) {
        return repository.existsById(id);
    }

    @Override
    public TenantSettings save(TenantSettings settings) {
        return toDomain(repository.save(toEntity(settings)));
    }

    @Override
    public void deleteById(UUID id) {
        repository.deleteById(id);
    }

    @Override
    public List<TenantSettings> findAll() {
        return repository.findAll().stream().map(this::toDomain).collect(Collectors.toList());
    }

    private TenantSettings toDomain(com.yoevent.auth_service.infrastructure.persistence.entity.TenantSettings e) {
        return TenantSettings.builder()
                .settingId(e.getSettingId())
                .tenantId(e.getTenant() != null ? e.getTenant().getTenantId() : null)
                .theme(e.getTheme())
                .timezone(e.getTimezone())
                .language(e.getLanguage())
                .currency(e.getCurrency())
                .customDomain(e.getCustomDomain())
                .emailSenderName(e.getEmailSenderName())
                .notificationPrefs(e.getNotificationPrefs())
                .primaryColor(e.getPrimaryColor())
                .secondaryColor(e.getSecondaryColor())
                .fontFamily(e.getFontFamily())
                .faviconUrl(e.getFaviconUrl())
                .accentColor(e.getAccentColor())
                .backgroundImageUrl(e.getBackgroundImageUrl())
                .socialLinks(e.getSocialLinks())
                .customCss(e.getCustomCss())
                .payoutMomoNumber(e.getPayoutMomoNumber())
                .payoutMomoProvider(e.getPayoutMomoProvider())
                .stripePayoutEnabled(e.getStripePayoutEnabled())
                .build();
    }

    private com.yoevent.auth_service.infrastructure.persistence.entity.TenantSettings toEntity(TenantSettings d) {
        Tenant tenant = null;
        if (d.getTenantId() != null) {
            tenant = new Tenant();
            tenant.setTenantId(d.getTenantId());
        }
        return com.yoevent.auth_service.infrastructure.persistence.entity.TenantSettings.builder()
                .settingId(d.getSettingId())
                .tenant(tenant)
                .theme(d.getTheme())
                .timezone(d.getTimezone())
                .language(d.getLanguage())
                .currency(d.getCurrency())
                .customDomain(d.getCustomDomain())
                .emailSenderName(d.getEmailSenderName())
                .notificationPrefs(d.getNotificationPrefs())
                .primaryColor(d.getPrimaryColor())
                .secondaryColor(d.getSecondaryColor())
                .fontFamily(d.getFontFamily())
                .faviconUrl(d.getFaviconUrl())
                .accentColor(d.getAccentColor())
                .backgroundImageUrl(d.getBackgroundImageUrl())
                .socialLinks(d.getSocialLinks())
                .customCss(d.getCustomCss())
                .payoutMomoNumber(d.getPayoutMomoNumber())
                .payoutMomoProvider(d.getPayoutMomoProvider())
                .stripePayoutEnabled(d.getStripePayoutEnabled())
                .build();
    }
}
