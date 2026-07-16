package com.yoevent.ticketing_service.infrastructure.web.mapper;

import com.yoevent.ticketing_service.domain.model.Registration;
import com.yoevent.ticketing_service.domain.model.TicketType;
import com.yoevent.ticketing_service.infrastructure.web.dto.RegistrationRequest;
import com.yoevent.ticketing_service.infrastructure.web.dto.RegistrationResponse;

public class RegistrationMapper {

    public static RegistrationResponse toResponse(Registration domain) {
        if (domain == null) return null;
        RegistrationResponse dto = new RegistrationResponse();
        dto.setRegistrationId(domain.getRegistrationId());
        dto.setTenantId(domain.getTenantId());
        dto.setEventId(domain.getEventId());
        dto.setUserId(domain.getUserId());
        dto.setTicketTypeId(domain.getTicketType() != null ? domain.getTicketType().getTicketId() : null);
        dto.setStatus(domain.getStatus());
        dto.setRegisteredAt(domain.getRegisteredAt());
        dto.setConfirmationCode(domain.getConfirmationCode());
        dto.setCheckedIn(domain.getCheckedIn());
        dto.setCheckedInAt(domain.getCheckedInAt());
        dto.setQrCode(domain.getQrCode());
        dto.setLocationId(domain.getLocationId());
        return dto;
    }

    public static Registration toDomain(RegistrationRequest request) {
        if (request == null) return null;
        TicketType ticketType = null;
        if (request.getTicketTypeId() != null) {
            ticketType = TicketType.builder().ticketId(request.getTicketTypeId()).build();
        }
        return Registration.builder()
                .tenantId(request.getTenantId())
                .eventId(request.getEventId())
                .userId(request.getUserId())
                .ticketType(ticketType)
                .status(request.getStatus())
                .registeredAt(request.getRegisteredAt())
                .confirmationCode(request.getConfirmationCode())
                .checkedIn(request.getCheckedIn())
                .checkedInAt(request.getCheckedInAt())
                .qrCode(request.getQrCode())
                .locationId(request.getLocationId())
                .build();
    }
}
