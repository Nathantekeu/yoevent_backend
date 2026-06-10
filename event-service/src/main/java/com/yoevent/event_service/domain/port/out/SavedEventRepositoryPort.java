package com.yoevent.event_service.domain.port.out;

import com.yoevent.event_service.domain.model.SavedEvent;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Output port (SPI) for SavedEvent persistence.
 * Implemented by the infrastructure adapter (SavedEventRepositoryAdapter).
 */
public interface SavedEventRepositoryPort {

    Optional<SavedEvent> findById(UUID id);

    List<SavedEvent> findAll();

    SavedEvent save(SavedEvent entity);

    void deleteById(UUID id);

    boolean existsById(UUID id);

    List<SavedEvent> findByUserId(UUID userId);

    Optional<SavedEvent> findByUserIdAndEventId(UUID userId, UUID eventId);

    boolean existsByUserIdAndEventId(UUID userId, UUID eventId);

    void delete(SavedEvent savedEvent);
}
