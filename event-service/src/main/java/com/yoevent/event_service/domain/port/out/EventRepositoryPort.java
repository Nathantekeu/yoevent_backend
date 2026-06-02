package com.yoevent.event_service.domain.port.out;

import com.yoevent.event_service.domain.model.Event;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Output port (SPI) for Event persistence.
 * Implemented by the infrastructure adapter (EventRepositoryAdapter).
 */
public interface EventRepositoryPort {

    Optional<Event> findById(UUID id);

    List<Event> findAll();

    Event save(Event entity);

    void deleteById(UUID id);

    boolean existsById(UUID id);

    List<Event> findByTenantId(UUID tenantId);

    long countByTenantId(UUID tenantId);
}
