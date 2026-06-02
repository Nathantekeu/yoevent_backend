package com.yoevent.ticketing_service.infrastructure.web.mapper;

import com.yoevent.ticketing_service.infrastructure.web.dto.TicketTypeRequest;
import com.yoevent.ticketing_service.infrastructure.web.dto.TicketTypeResponse;
import com.yoevent.ticketing_service.infrastructure.persistence.entity.TicketType;


public class TicketTypeMapper {

    public static TicketTypeResponse toDto(TicketType entity) {
        if (entity == null) return null;
        TicketTypeResponse dto = new TicketTypeResponse();
        dto.setTicketId(entity.getTicketId());
        dto.setEventId(entity.getEventId());
        dto.setName(entity.getName());
        dto.setDescription(entity.getDescription());
        dto.setPrice(entity.getPrice());
        dto.setCurrency(entity.getCurrency());
        dto.setQuantityAvailable(entity.getQuantityAvailable());
        dto.setQuantitySold(entity.getQuantitySold());
        dto.setSaleStart(entity.getSaleStart());
        dto.setSaleEnd(entity.getSaleEnd());
        dto.setMaxPerOrder(entity.getMaxPerOrder());
        return dto;
    }

    public static TicketType toEntity(TicketTypeRequest request) {
        if (request == null) return null;
        TicketType entity = new TicketType();
        entity.setEventId(request.getEventId());
        entity.setName(request.getName());
        entity.setDescription(request.getDescription());
        entity.setPrice(request.getPrice());
        entity.setCurrency(request.getCurrency());
        entity.setQuantityAvailable(request.getQuantityAvailable());
        entity.setQuantitySold(request.getQuantitySold());
        entity.setSaleStart(request.getSaleStart());
        entity.setSaleEnd(request.getSaleEnd());
        entity.setMaxPerOrder(request.getMaxPerOrder());
        return entity;
    }
}