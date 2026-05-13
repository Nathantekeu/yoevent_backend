package com.yoevent.auth_service.dto;

import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import lombok.Builder;
import java.util.UUID;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.LocalDate;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TenantSettingsResponse {
    private UUID settingId;
    private UUID tenantId;
    private String theme;
    private String timezone;
    private String language;
    private String currency;
    private String customDomain;
    private String emailSenderName;
    private String notificationPrefs;
}
