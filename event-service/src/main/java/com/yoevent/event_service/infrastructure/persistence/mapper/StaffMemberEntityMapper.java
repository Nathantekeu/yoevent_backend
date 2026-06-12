package com.yoevent.event_service.infrastructure.persistence.mapper;

import com.yoevent.event_service.domain.model.StaffMember;

public final class StaffMemberEntityMapper {

    private StaffMemberEntityMapper() {
    }

    public static StaffMember toDomain(com.yoevent.event_service.infrastructure.persistence.entity.StaffMember e) {
        if (e == null) return null;
        return StaffMember.builder()
                .staffId(e.getStaffId())
                .tenantId(e.getTenantId())
                .userId(e.getUserId())
                .name(e.getName())
                .email(e.getEmail())
                .role(e.getRole())
                .shiftStart(e.getShiftStart())
                .shiftEnd(e.getShiftEnd())
                .checkInTime(e.getCheckInTime())
                .status(e.getStatus())
                .notes(e.getNotes())
                .event(e.getEvent() != null ? RelationRefs.eventDomain(e.getEvent().getEventId()) : null)
                .locationId(e.getLocationId())
                .build();
    }

    public static com.yoevent.event_service.infrastructure.persistence.entity.StaffMember toEntity(StaffMember d) {
        if (d == null) return null;
        return com.yoevent.event_service.infrastructure.persistence.entity.StaffMember.builder()
                .staffId(d.getStaffId())
                .tenantId(d.getTenantId())
                .userId(d.getUserId())
                .name(d.getName())
                .email(d.getEmail())
                .role(d.getRole())
                .shiftStart(d.getShiftStart())
                .shiftEnd(d.getShiftEnd())
                .checkInTime(d.getCheckInTime())
                .status(d.getStatus())
                .notes(d.getNotes())
                .event(d.getEvent() != null ? RelationRefs.eventEntity(d.getEvent().getEventId()) : null)
                .locationId(d.getLocationId())
                .build();
    }
}
