package com.yoevent.ticketing_service.domain.port.out;

import com.yoevent.ticketing_service.domain.model.TicketType;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Output port (SPI) for TicketType persistence.
 * Implemented by the infrastructure adapter (TicketTypeRepositoryAdapter).
 */
public interface TicketTypeRepositoryPort {

    Optional<TicketType> findById(UUID id);

    List<TicketType> findAll();

    TicketType save(TicketType entity);

    void deleteById(UUID id);

    boolean existsById(UUID id);
}
