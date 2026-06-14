package com.yoevent.event_service.domain.port.out;

import com.yoevent.event_service.domain.model.EventSchedule;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Output port (SPI) for EventSchedule persistence.
 * Implemented by the infrastructure adapter (EventScheduleRepositoryAdapter).
 */
public interface EventScheduleRepositoryPort {

    Optional<EventSchedule> findById(UUID id);

    List<EventSchedule> findAll();

    EventSchedule save(EventSchedule entity);

    void deleteById(UUID id);

    boolean existsById(UUID id);

    List<EventSchedule> findByEventId(UUID eventId);
    List<EventSchedule> findByLocationId(UUID locationId);
    List<EventSchedule> findByEventIds(java.util.Collection<UUID> eventIds);
}
