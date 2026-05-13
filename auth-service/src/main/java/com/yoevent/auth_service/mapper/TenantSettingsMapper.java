package com.yoevent.auth_service.mapper;

import com.yoevent.auth_service.dto.TenantSettingsRequest;
import com.yoevent.auth_service.dto.TenantSettingsResponse;
import com.yoevent.auth_service.entity.TenantSettings;

public class TenantSettingsMapper {

    public static TenantSettingsResponse toDto(TenantSettings entity) {
        if (entity == null) return null;
        TenantSettingsResponse dto = new TenantSettingsResponse();
        dto.setSettingId(entity.getSettingId());
        dto.setTenantId(entity.getTenant() != null ? entity.getTenant().getTenantId() : null);
        dto.setTheme(entity.getTheme());
        dto.setTimezone(entity.getTimezone());
        dto.setLanguage(entity.getLanguage());
        dto.setCurrency(entity.getCurrency());
        dto.setCustomDomain(entity.getCustomDomain());
        dto.setEmailSenderName(entity.getEmailSenderName());
        dto.setNotificationPrefs(entity.getNotificationPrefs());
        return dto;
    }

    public static TenantSettings toEntity(TenantSettingsRequest request) {
        if (request == null) return null;
        TenantSettings entity = new TenantSettings();
        if (request.getTenantId() != null) {
            com.yoevent.auth_service.entity.Tenant related = new com.yoevent.auth_service.entity.Tenant();
            related.setTenantId(request.getTenantId());
            entity.setTenant(related);
        }
        entity.setTheme(request.getTheme());
        entity.setTimezone(request.getTimezone());
        entity.setLanguage(request.getLanguage());
        entity.setCurrency(request.getCurrency());
        entity.setCustomDomain(request.getCustomDomain());
        entity.setEmailSenderName(request.getEmailSenderName());
        entity.setNotificationPrefs(request.getNotificationPrefs());
        return entity;
    }
}
