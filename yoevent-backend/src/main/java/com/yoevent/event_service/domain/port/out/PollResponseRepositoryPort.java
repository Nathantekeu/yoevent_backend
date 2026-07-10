package com.yoevent.event_service.domain.port.out;

import com.yoevent.event_service.domain.model.PollResponse;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Output port (SPI) for PollResponse persistence.
 * Implemented by the infrastructure adapter (PollResponseRepositoryAdapter).
 */
public interface PollResponseRepositoryPort {

    Optional<PollResponse> findById(UUID id);

    List<PollResponse> findAll();

    PollResponse save(PollResponse entity);

    void deleteById(UUID id);

    boolean existsById(UUID id);

    boolean existsByPollAndUser(UUID pollId, UUID userId);
}
