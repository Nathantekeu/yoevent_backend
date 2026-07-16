package com.yoevent.event_service.infrastructure.persistence.mapper;

import com.yoevent.event_service.domain.model.EventParticipant;

public final class EventParticipantEntityMapper {

    private EventParticipantEntityMapper() {}

    public static EventParticipant toDomain(com.yoevent.event_service.infrastructure.persistence.entity.EventParticipant entity) {
        if (entity == null) return null;
        return EventParticipant.builder()
                .tenantId(entity.getTenantId())
                .id(entity.getId())
                .event(RelationRefs.eventDomain(entity.getEvent() != null ? entity.getEvent().getEventId() : null))
                .person(PersonEntityMapper.toDomain(entity.getPerson()))
                .role(RoleEntityMapper.toDomain(entity.getRole()))
                .status(entity.getStatus())
                .badgeId(entity.getBadgeId())
                .checkInTime(entity.getCheckInTime())
                .checkOutTime(entity.getCheckOutTime())
                .notes(entity.getNotes())
                .availability(entity.getAvailability())
                .build();
    }

    public static com.yoevent.event_service.infrastructure.persistence.entity.EventParticipant toEntity(EventParticipant domain) {
        if (domain == null) return null;
        return com.yoevent.event_service.infrastructure.persistence.entity.EventParticipant.builder()
                .tenantId(domain.getTenantId())
                .id(domain.getId())
                .event(RelationRefs.eventEntity(domain.getEvent() != null ? domain.getEvent().getEventId() : null))
                .person(PersonEntityMapper.toEntity(domain.getPerson()))
                .role(RoleEntityMapper.toEntity(domain.getRole()))
                .status(domain.getStatus())
                .badgeId(domain.getBadgeId())
                .checkInTime(domain.getCheckInTime())
                .checkOutTime(domain.getCheckOutTime())
                .notes(domain.getNotes())
                .availability(domain.getAvailability())
                .build();
    }
}
