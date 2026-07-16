package com.yoevent.event_service.infrastructure.web.mapper;

import com.yoevent.event_service.infrastructure.web.dto.VolunteerOpeningRequest;
import com.yoevent.event_service.infrastructure.web.dto.VolunteerOpeningResponse;
import com.yoevent.event_service.infrastructure.persistence.entity.VolunteerOpening;

public class VolunteerOpeningMapper {

    public static VolunteerOpeningResponse toDto(VolunteerOpening entity) {
        if (entity == null) return null;
        VolunteerOpeningResponse dto = new VolunteerOpeningResponse();
        dto.setOpeningId(entity.getOpeningId());
        dto.setEventId(entity.getEvent() != null ? entity.getEvent().getEventId() : null);
        dto.setTenantId(entity.getTenantId());
        dto.setTitle(entity.getTitle());
        dto.setDescription(entity.getDescription());
        dto.setRequirements(entity.getRequirements());
        dto.setApplicationStart(entity.getApplicationStart());
        dto.setApplicationEnd(entity.getApplicationEnd());
        dto.setMaxVolunteers(entity.getMaxVolunteers());
        dto.setStatus(entity.getStatus());
        dto.setLocationId(entity.getLocationId());
        return dto;
    }

    public static VolunteerOpening toEntity(VolunteerOpeningRequest request) {
        if (request == null) return null;
        VolunteerOpening entity = new VolunteerOpening();
        if (request.getEventId() != null) {
            com.yoevent.event_service.infrastructure.persistence.entity.Event related =
                new com.yoevent.event_service.infrastructure.persistence.entity.Event();
            related.setEventId(request.getEventId());
            entity.setEvent(related);
        }
        entity.setTenantId(request.getTenantId());
        entity.setTitle(request.getTitle());
        entity.setDescription(request.getDescription());
        entity.setRequirements(request.getRequirements());
        entity.setApplicationStart(request.getApplicationStart());
        entity.setApplicationEnd(request.getApplicationEnd());
        entity.setMaxVolunteers(request.getMaxVolunteers());
        entity.setStatus(request.getStatus() != null ? request.getStatus() : "ACTIVE");
        entity.setLocationId(request.getLocationId());
        return entity;
    }
}
