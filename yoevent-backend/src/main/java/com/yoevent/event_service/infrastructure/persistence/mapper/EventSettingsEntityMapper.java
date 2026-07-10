package com.yoevent.event_service.infrastructure.persistence.mapper;

import com.yoevent.event_service.domain.model.EventSettings;

public final class EventSettingsEntityMapper {

    private EventSettingsEntityMapper() {
    }

    public static EventSettings toDomain(com.yoevent.event_service.infrastructure.persistence.entity.EventSettings e) {
        if (e == null) return null;
        return EventSettings.builder()
                                .settingId(e.getSettingId())
                .tenantId(e.getTenantId())
                .allowWaitlist(e.getAllowWaitlist())
                .requireApproval(e.getRequireApproval())
                .showAttendeeCount(e.getShowAttendeeCount())
                .enableNetworking(e.getEnableNetworking())
                .enableLiveStream(e.getEnableLiveStream())
                .customFields(e.getCustomFields())
                .event(e.getEvent() != null ? RelationRefs.eventDomain(e.getEvent().getEventId()) : null)
                .build();
    }

    public static com.yoevent.event_service.infrastructure.persistence.entity.EventSettings toEntity(EventSettings d) {
        if (d == null) return null;
        return com.yoevent.event_service.infrastructure.persistence.entity.EventSettings.builder()
                                .settingId(d.getSettingId())
                .tenantId(d.getTenantId())
                .allowWaitlist(d.getAllowWaitlist())
                .requireApproval(d.getRequireApproval())
                .showAttendeeCount(d.getShowAttendeeCount())
                .enableNetworking(d.getEnableNetworking())
                .enableLiveStream(d.getEnableLiveStream())
                .customFields(d.getCustomFields())
                .event(d.getEvent() != null ? RelationRefs.eventEntity(d.getEvent().getEventId()) : null)
                .build();
    }
}
