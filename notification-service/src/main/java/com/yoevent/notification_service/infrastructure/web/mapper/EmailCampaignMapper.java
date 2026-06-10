package com.yoevent.notification_service.infrastructure.web.mapper;

import com.yoevent.notification_service.domain.model.EmailCampaign;
import com.yoevent.notification_service.infrastructure.web.dto.EmailCampaignRequest;
import com.yoevent.notification_service.infrastructure.web.dto.EmailCampaignResponse;

public class EmailCampaignMapper {

    public static EmailCampaignResponse toDto(EmailCampaign domain) {
        if (domain == null) return null;
        EmailCampaignResponse dto = new EmailCampaignResponse();
        dto.setCampaignId(domain.getCampaignId());
        dto.setTenantId(domain.getTenantId());
        dto.setEventId(domain.getEventId());
        dto.setSubject(domain.getSubject());
        dto.setBody(domain.getBody());
        dto.setTargetAudience(domain.getTargetAudience());
        dto.setScheduledAt(domain.getScheduledAt());
        dto.setStatus(domain.getStatus());
        return dto;
    }

    public static EmailCampaign toDomain(EmailCampaignRequest request) {
        if (request == null) return null;
        return EmailCampaign.builder()
                .tenantId(request.getTenantId())
                .eventId(request.getEventId())
                .subject(request.getSubject())
                .body(request.getBody())
                .targetAudience(request.getTargetAudience())
                .scheduledAt(request.getScheduledAt())
                .status(request.getStatus())
                .build();
    }
}
