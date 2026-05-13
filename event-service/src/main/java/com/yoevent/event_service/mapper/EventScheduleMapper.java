package com.yoevent.event_service.mapper;

import com.yoevent.event_service.dto.EventScheduleRequest;
import com.yoevent.event_service.dto.EventScheduleResponse;
import com.yoevent.event_service.entity.EventSchedule;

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
        return dto;
    }

    public static EventSchedule toEntity(EventScheduleRequest request) {
        if (request == null) return null;
        EventSchedule entity = new EventSchedule();
        if (request.getEventId() != null) {
            com.yoevent.event_service.entity.Event related = new com.yoevent.event_service.entity.Event();
            related.setEventId(request.getEventId());
            entity.setEvent(related);
        }
        entity.setStartDatetime(request.getStartDatetime());
        entity.setEndDatetime(request.getEndDatetime());
        entity.setTimezone(request.getTimezone());
        entity.setRecurrenceRule(request.getRecurrenceRule());
        return entity;
    }
}
