package com.yoevent.ticketing_service.infrastructure.web.mapper;

import com.yoevent.ticketing_service.domain.model.TicketType;
import com.yoevent.ticketing_service.infrastructure.web.dto.TicketTypeRequest;
import com.yoevent.ticketing_service.infrastructure.web.dto.TicketTypeResponse;

public class TicketTypeMapper {

    public static TicketTypeResponse toResponse(TicketType domain) {
        if (domain == null) return null;
        TicketTypeResponse dto = new TicketTypeResponse();
        dto.setTicketId(domain.getTicketId());
        dto.setEventId(domain.getEventId());
        dto.setName(domain.getName());
        dto.setDescription(domain.getDescription());
        dto.setPrice(domain.getPrice());
        dto.setCurrency(domain.getCurrency());
        dto.setQuantityAvailable(domain.getQuantityAvailable());
        dto.setQuantitySold(domain.getQuantitySold());
        dto.setSaleStart(domain.getSaleStart());
        dto.setSaleEnd(domain.getSaleEnd());
        dto.setMaxPerOrder(domain.getMaxPerOrder());
        dto.setLocationId(domain.getLocationId());
        dto.setTenantId(domain.getTenantId());
        return dto;
    }

    public static TicketType toDomain(TicketTypeRequest request) {
        if (request == null) return null;
        return TicketType.builder()
                .eventId(request.getEventId())
                .name(request.getName())
                .description(request.getDescription())
                .price(request.getPrice())
                .currency(request.getCurrency())
                .quantityAvailable(request.getQuantityAvailable())
                .quantitySold(request.getQuantitySold())
                .saleStart(request.getSaleStart())
                .saleEnd(request.getSaleEnd())
                .maxPerOrder(request.getMaxPerOrder())
                .locationId(request.getLocationId())
                .build();
    }
}
