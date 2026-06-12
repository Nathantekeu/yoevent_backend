package com.yoevent.event_service.infrastructure.web.mapper;

import com.yoevent.event_service.infrastructure.web.dto.StaffMemberRequest;
import com.yoevent.event_service.infrastructure.web.dto.StaffMemberResponse;
import com.yoevent.event_service.infrastructure.persistence.entity.StaffMember;

public class StaffMemberMapper {

    public static StaffMemberResponse toDto(StaffMember entity) {
        if (entity == null) return null;
        StaffMemberResponse dto = new StaffMemberResponse();
        dto.setStaffId(entity.getStaffId());
        dto.setEventId(entity.getEvent() != null ? entity.getEvent().getEventId() : null);
        dto.setTenantId(entity.getTenantId());
        dto.setUserId(entity.getUserId());
        dto.setName(entity.getName());
        dto.setEmail(entity.getEmail());
        dto.setRole(entity.getRole());
        dto.setShiftStart(entity.getShiftStart());
        dto.setShiftEnd(entity.getShiftEnd());
        dto.setCheckInTime(entity.getCheckInTime());
        dto.setStatus(entity.getStatus());
        dto.setNotes(entity.getNotes());
        dto.setLocationId(entity.getLocationId());
        return dto;
    }

    public static StaffMember toEntity(StaffMemberRequest request) {
        if (request == null) return null;
        StaffMember entity = new StaffMember();
        if (request.getEventId() != null) {
            com.yoevent.event_service.infrastructure.persistence.entity.Event related = new com.yoevent.event_service.infrastructure.persistence.entity.Event();
            related.setEventId(request.getEventId());
            entity.setEvent(related);
        }
        entity.setTenantId(request.getTenantId());
        entity.setUserId(request.getUserId());
        entity.setName(request.getName());
        entity.setEmail(request.getEmail());
        entity.setRole(request.getRole());
        entity.setShiftStart(request.getShiftStart());
        entity.setShiftEnd(request.getShiftEnd());
        entity.setNotes(request.getNotes());
        entity.setLocationId(request.getLocationId());
        return entity;
    }
}
