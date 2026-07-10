package com.yoevent.event_service.domain.port.out;

import com.yoevent.event_service.domain.model.Poll;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Output port (SPI) for Poll persistence.
 * Implemented by the infrastructure adapter (PollRepositoryAdapter).
 */
public interface PollRepositoryPort {

    Optional<Poll> findById(UUID id);

    List<Poll> findAll();

    Poll save(Poll entity);

    void deleteById(UUID id);

    boolean existsById(UUID id);
}
