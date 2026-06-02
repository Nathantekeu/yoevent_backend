package com.yoevent.event_service.domain.port.out;

import com.yoevent.event_service.domain.model.EventCategory;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Output port (SPI) for EventCategory persistence.
 * Implemented by the infrastructure adapter (EventCategoryRepositoryAdapter).
 */
public interface EventCategoryRepositoryPort {

    Optional<EventCategory> findById(UUID id);

    List<EventCategory> findAll();

    EventCategory save(EventCategory entity);

    void deleteById(UUID id);

    boolean existsById(UUID id);
}
