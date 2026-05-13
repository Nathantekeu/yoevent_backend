package com.yoevent.notification_service.dto;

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
public class EmailCampaignResponse {
    private UUID campaignId;
    private UUID tenantId;
    private UUID eventId;
    private String subject;
    private String body;
    private String targetAudience;
    private LocalDateTime scheduledAt;
    private String status;
}
