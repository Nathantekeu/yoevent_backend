package com.yoevent.notification_service.infrastructure.web.dto;

import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import lombok.Builder;
import java.util.UUID;
import java.time.LocalDateTime;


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