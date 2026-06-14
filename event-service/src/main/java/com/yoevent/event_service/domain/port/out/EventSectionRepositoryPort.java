package com.yoevent.event_service.domain.port.out;

import com.yoevent.event_service.domain.model.EventSection;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Output port (SPI) for EventSection persistence.
 * Implemented by the infrastructure adapter (JpaEventSectionRepositoryAdapter).
 */
public interface EventSectionRepositoryPort {

    Optional<EventSection> findById(UUID id);

    List<EventSection> findAll();

    EventSection save(EventSection entity);

    void deleteById(UUID id);

    boolean existsById(UUID id);

    List<EventSection> findByEventId(UUID eventId);
    List<EventSection> findByEventIds(java.util.Collection<UUID> eventIds);
}
