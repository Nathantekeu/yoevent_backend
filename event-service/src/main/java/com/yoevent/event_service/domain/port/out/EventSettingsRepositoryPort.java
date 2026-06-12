package com.yoevent.event_service.domain.port.out;

import com.yoevent.event_service.domain.model.EventSettings;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Output port (SPI) for EventSettings persistence.
 * Implemented by the infrastructure adapter (EventSettingsRepositoryAdapter).
 */
public interface EventSettingsRepositoryPort {

    Optional<EventSettings> findById(UUID id);

    Optional<EventSettings> findByEventId(UUID eventId);

    List<EventSettings> findAll();

    EventSettings save(EventSettings entity);

    void deleteById(UUID id);

    boolean existsById(UUID id);
}
