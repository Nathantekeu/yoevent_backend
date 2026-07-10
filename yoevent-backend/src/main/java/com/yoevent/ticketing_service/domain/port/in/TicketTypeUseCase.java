package com.yoevent.ticketing_service.domain.port.in;

import com.yoevent.ticketing_service.domain.model.TicketType;

import java.util.List;
import java.util.UUID;

public interface TicketTypeUseCase {

    List<TicketType> findAll();

    List<TicketType> findByEventId(UUID eventId);

    TicketType findById(UUID id);

    TicketType save(TicketType ticketType);

    TicketType update(UUID id, TicketType ticketType);

    void deleteById(UUID id);
    List<TicketType> findByLocationId(UUID locationId);
}
