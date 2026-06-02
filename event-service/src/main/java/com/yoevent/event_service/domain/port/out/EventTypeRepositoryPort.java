package com.yoevent.event_service.domain.port.out;

import com.yoevent.event_service.domain.model.EventType;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Output port (SPI) for EventType persistence.
 * Implemented by the infrastructure adapter (EventTypeRepositoryAdapter).
 */
public interface EventTypeRepositoryPort {

    Optional<EventType> findById(UUID id);

    List<EventType> findAll();

    EventType save(EventType entity);

    void deleteById(UUID id);

    boolean existsById(UUID id);
}
