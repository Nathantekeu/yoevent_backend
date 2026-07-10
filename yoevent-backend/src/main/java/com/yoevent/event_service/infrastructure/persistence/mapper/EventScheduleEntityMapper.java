package com.yoevent.event_service.infrastructure.persistence.mapper;

import com.yoevent.event_service.domain.model.EventSchedule;

public final class EventScheduleEntityMapper {

    private EventScheduleEntityMapper() {
    }

    public static EventSchedule toDomain(com.yoevent.event_service.infrastructure.persistence.entity.EventSchedule e) {
        if (e == null) return null;
        return EventSchedule.builder()
                .scheduleId(e.getScheduleId())
                .tenantId(e.getTenantId())
                .event(e.getEvent() != null ? RelationRefs.eventDomain(e.getEvent().getEventId()) : null)
                .startDatetime(e.getStartDatetime())
                .endDatetime(e.getEndDatetime())
                .timezone(e.getTimezone())
                .recurrenceRule(e.getRecurrenceRule())
                .locationId(e.getLocationId())
                .build();
    }

    public static com.yoevent.event_service.infrastructure.persistence.entity.EventSchedule toEntity(EventSchedule d) {
        if (d == null) return null;
        return com.yoevent.event_service.infrastructure.persistence.entity.EventSchedule.builder()
                .scheduleId(d.getScheduleId())
                .tenantId(d.getTenantId())
                .event(d.getEvent() != null ? RelationRefs.eventEntity(d.getEvent().getEventId()) : null)
                .startDatetime(d.getStartDatetime())
                .endDatetime(d.getEndDatetime())
                .timezone(d.getTimezone())
                .recurrenceRule(d.getRecurrenceRule())
                .locationId(d.getLocationId())
                .build();
    }
}
