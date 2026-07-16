package com.yoevent.event_service.infrastructure.web.mapper;

import com.yoevent.event_service.infrastructure.web.dto.EventScheduleRequest;
import com.yoevent.event_service.infrastructure.web.dto.EventScheduleResponse;
import com.yoevent.event_service.infrastructure.persistence.entity.EventSchedule;


public class EventScheduleMapper {

    public static EventScheduleResponse toDto(EventSchedule entity) {
        if (entity == null) return null;
        EventScheduleResponse dto = new EventScheduleResponse();
        dto.setScheduleId(entity.getScheduleId());
        dto.setEventId(entity.getEvent() != null ? entity.getEvent().getEventId() : null);
        dto.setStartDatetime(entity.getStartDatetime());
        dto.setEndDatetime(entity.getEndDatetime());
        dto.setTimezone(entity.getTimezone());
        dto.setRecurrenceRule(entity.getRecurrenceRule());
        dto.setLocationId(entity.getLocationId());
        dto.setTenantId(entity.getTenantId());
        return dto;
    }

    public static EventSchedule toEntity(EventScheduleRequest request) {
        if (request == null) return null;
        EventSchedule entity = new EventSchedule();
        if (request.getEventId() != null) {
            com.yoevent.event_service.infrastructure.persistence.entity.Event related = new com.yoevent.event_service.infrastructure.persistence.entity.Event();
            related.setEventId(request.getEventId());
            entity.setEvent(related);
        }
        entity.setStartDatetime(request.getStartDatetime());
        entity.setEndDatetime(request.getEndDatetime());
        entity.setTimezone(request.getTimezone());
        entity.setRecurrenceRule(request.getRecurrenceRule());
        entity.setLocationId(request.getLocationId());
        return entity;
    }
}