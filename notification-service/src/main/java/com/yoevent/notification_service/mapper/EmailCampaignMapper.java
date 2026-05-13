package com.yoevent.notification_service.mapper;

import com.yoevent.notification_service.dto.EmailCampaignRequest;
import com.yoevent.notification_service.dto.EmailCampaignResponse;
import com.yoevent.notification_service.entity.EmailCampaign;

public class EmailCampaignMapper {

    public static EmailCampaignResponse toDto(EmailCampaign entity) {
        if (entity == null) return null;
        EmailCampaignResponse dto = new EmailCampaignResponse();
        dto.setCampaignId(entity.getCampaignId());
        dto.setTenantId(entity.getTenantId());
        dto.setEventId(entity.getEventId());
        dto.setSubject(entity.getSubject());
        dto.setBody(entity.getBody());
        dto.setTargetAudience(entity.getTargetAudience());
        dto.setScheduledAt(entity.getScheduledAt());
        dto.setStatus(entity.getStatus());
        return dto;
    }

    public static EmailCampaign toEntity(EmailCampaignRequest request) {
        if (request == null) return null;
        EmailCampaign entity = new EmailCampaign();
        entity.setTenantId(request.getTenantId());
        entity.setEventId(request.getEventId());
        entity.setSubject(request.getSubject());
        entity.setBody(request.getBody());
        entity.setTargetAudience(request.getTargetAudience());
        entity.setScheduledAt(request.getScheduledAt());
        entity.setStatus(request.getStatus());
        return entity;
    }
}
