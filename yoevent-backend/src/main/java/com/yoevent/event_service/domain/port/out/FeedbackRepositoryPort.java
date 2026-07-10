package com.yoevent.event_service.domain.port.out;

import com.yoevent.event_service.domain.model.Feedback;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Output port (SPI) for Feedback persistence.
 * Implemented by the infrastructure adapter (FeedbackRepositoryAdapter).
 */
public interface FeedbackRepositoryPort {

    Optional<Feedback> findById(UUID id);

    List<Feedback> findAll();

    Feedback save(Feedback entity);

    void deleteById(UUID id);

    boolean existsById(UUID id);
}
