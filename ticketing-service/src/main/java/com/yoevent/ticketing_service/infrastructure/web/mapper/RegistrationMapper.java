package com.yoevent.ticketing_service.infrastructure.web.mapper;

import com.yoevent.ticketing_service.infrastructure.web.dto.RegistrationRequest;
import com.yoevent.ticketing_service.infrastructure.web.dto.RegistrationResponse;
import com.yoevent.ticketing_service.infrastructure.persistence.entity.Registration;


public class RegistrationMapper {

    public static RegistrationResponse toDto(Registration entity) {
        if (entity == null) return null;
        RegistrationResponse dto = new RegistrationResponse();
        dto.setRegistrationId(entity.getRegistrationId());
        dto.setTenantId(entity.getTenantId());
        dto.setEventId(entity.getEventId());
        dto.setUserId(entity.getUserId());
        dto.setTicketTypeId(entity.getTicketType() != null ? entity.getTicketType().getTicketId() : null);
        dto.setStatus(entity.getStatus());
        dto.setRegisteredAt(entity.getRegisteredAt());
        dto.setConfirmationCode(entity.getConfirmationCode());
        dto.setCheckedIn(entity.getCheckedIn());
        dto.setCheckedInAt(entity.getCheckedInAt());
        dto.setQrCode(entity.getQrCode());
        return dto;
    }

    public static Registration toEntity(RegistrationRequest request) {
        if (request == null) return null;
        Registration entity = new Registration();
        entity.setEventId(request.getEventId());
        entity.setUserId(request.getUserId());
        if (request.getTicketTypeId() != null) {
            com.yoevent.ticketing_service.infrastructure.persistence.entity.TicketType related = new com.yoevent.ticketing_service.infrastructure.persistence.entity.TicketType();
            related.setTicketId(request.getTicketTypeId());
            entity.setTicketType(related);
        }
        entity.setStatus(request.getStatus());
        entity.setRegisteredAt(request.getRegisteredAt());
        entity.setConfirmationCode(request.getConfirmationCode());
        entity.setCheckedIn(request.getCheckedIn());
        entity.setCheckedInAt(request.getCheckedInAt());
        entity.setQrCode(request.getQrCode());
        return entity;
    }
}