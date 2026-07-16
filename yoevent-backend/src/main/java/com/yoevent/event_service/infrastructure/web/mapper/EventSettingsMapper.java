package com.yoevent.event_service.infrastructure.web.mapper;

import com.yoevent.event_service.infrastructure.web.dto.EventSettingsRequest;
import com.yoevent.event_service.infrastructure.web.dto.EventSettingsResponse;
import com.yoevent.event_service.infrastructure.persistence.entity.EventSettings;


public class EventSettingsMapper {

    public static EventSettingsResponse toDto(EventSettings entity) {
        if (entity == null) return null;
        EventSettingsResponse dto = new EventSettingsResponse();
        dto.setSettingId(entity.getSettingId());
        dto.setEventId(entity.getEvent() != null ? entity.getEvent().getEventId() : null);
        dto.setAllowWaitlist(entity.getAllowWaitlist());
        dto.setRequireApproval(entity.getRequireApproval());
        dto.setShowAttendeeCount(entity.getShowAttendeeCount());
        dto.setEnableNetworking(entity.getEnableNetworking());
        dto.setEnableLiveStream(entity.getEnableLiveStream());
        dto.setCustomFields(entity.getCustomFields());
        dto.setTenantId(entity.getTenantId());
        return dto;
    }

    public static EventSettings toEntity(EventSettingsRequest request) {
        if (request == null) return null;
        EventSettings entity = new EventSettings();
        if (request.getEventId() != null) {
            com.yoevent.event_service.infrastructure.persistence.entity.Event related = new com.yoevent.event_service.infrastructure.persistence.entity.Event();
            related.setEventId(request.getEventId());
            entity.setEvent(related);
        }
        entity.setAllowWaitlist(request.getAllowWaitlist());
        entity.setRequireApproval(request.getRequireApproval());
        entity.setShowAttendeeCount(request.getShowAttendeeCount());
        entity.setEnableNetworking(request.getEnableNetworking());
        entity.setEnableLiveStream(request.getEnableLiveStream());
        entity.setCustomFields(request.getCustomFields());
        return entity;
    }
}