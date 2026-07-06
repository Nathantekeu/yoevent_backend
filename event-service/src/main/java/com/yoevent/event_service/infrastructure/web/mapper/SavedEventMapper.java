package com.yoevent.event_service.infrastructure.web.mapper;

import com.yoevent.event_service.infrastructure.web.dto.SavedEventRequest;
import com.yoevent.event_service.infrastructure.web.dto.SavedEventResponse;
import com.yoevent.event_service.infrastructure.persistence.entity.SavedEvent;
import com.yoevent.event_service.infrastructure.persistence.entity.Event;


public class SavedEventMapper {
    public static SavedEvent toEntity(SavedEventRequest request, Event event) {
        return SavedEvent.builder()
                .tenantId(request.getTenantId())
                .userId(request.getUserId())
                .event(event)
                .build();
    }

    public static SavedEventResponse toDto(SavedEvent entity) {
        return SavedEventResponse.builder()
                .id(entity.getId())
                .tenantId(entity.getTenantId())
                .userId(entity.getUserId())
                .eventId(entity.getEvent() != null ? entity.getEvent().getEventId() : null)
                .eventTitle(entity.getEvent() != null ? entity.getEvent().getTitle() : null)
                .createdAt(entity.getCreatedAt())
                .build();
    }
}