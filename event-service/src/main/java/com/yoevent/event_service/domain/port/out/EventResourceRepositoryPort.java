package com.yoevent.event_service.domain.port.out;

import com.yoevent.event_service.domain.model.EventResource;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface EventResourceRepositoryPort {
    Optional<EventResource> findById(UUID id);
    List<EventResource> findAll();
    List<EventResource> findByEventId(UUID eventId);
    EventResource save(EventResource entity);
    void deleteById(UUID id);
    boolean existsById(UUID id);
    List<EventResource> findByLocationId(UUID locationId);
}
