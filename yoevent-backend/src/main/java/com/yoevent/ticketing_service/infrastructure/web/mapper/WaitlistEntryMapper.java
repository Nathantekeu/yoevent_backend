package com.yoevent.ticketing_service.infrastructure.web.mapper;

import com.yoevent.ticketing_service.domain.model.WaitlistEntry;
import com.yoevent.ticketing_service.infrastructure.web.dto.WaitlistEntryRequest;
import com.yoevent.ticketing_service.infrastructure.web.dto.WaitlistEntryResponse;

public class WaitlistEntryMapper {

    public static WaitlistEntryResponse toResponse(WaitlistEntry domain) {
        if (domain == null) return null;
        return WaitlistEntryResponse.builder()
                .waitlistId(domain.getWaitlistId())
                .tenantId(domain.getTenantId())
                .eventId(domain.getEventId())
                .ticketTypeId(domain.getTicketTypeId())
                .userId(domain.getUserId())
                .email(domain.getEmail())
                .name(domain.getName())
                .position(domain.getPosition())
                .status(domain.getStatus())
                .addedAt(domain.getAddedAt())
                .notifiedAt(domain.getNotifiedAt())
                .locationId(domain.getLocationId())
                .build();
    }

    public static WaitlistEntry toDomain(WaitlistEntryRequest request) {
        if (request == null) return null;
        return WaitlistEntry.builder()
                .tenantId(request.getTenantId())
                .eventId(request.getEventId())
                .ticketTypeId(request.getTicketTypeId())
                .userId(request.getUserId())
                .email(request.getEmail())
                .name(request.getName())
                .locationId(request.getLocationId())
                .build();
    }
}
