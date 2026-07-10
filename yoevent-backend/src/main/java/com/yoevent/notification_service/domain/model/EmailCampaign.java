package com.yoevent.notification_service.domain.model;

import java.time.LocalDateTime;
import java.util.UUID;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
/** Domain model: EmailCampaign. Pure POJO — no framework dependencies. */
public class EmailCampaign {

    private UUID campaignId;

    private UUID tenantId;

    private UUID eventId;

    private String subject;

    private String body;

    private String targetAudience;

    private LocalDateTime scheduledAt;

    private String status;

}