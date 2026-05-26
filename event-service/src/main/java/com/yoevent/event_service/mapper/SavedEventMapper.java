package com.yoevent.event_service.mapper;

import com.yoevent.event_service.dto.SavedEventRequest;
import com.yoevent.event_service.dto.SavedEventResponse;
import com.yoevent.event_service.entity.SavedEvent;
import com.yoevent.event_service.entity.Event;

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
