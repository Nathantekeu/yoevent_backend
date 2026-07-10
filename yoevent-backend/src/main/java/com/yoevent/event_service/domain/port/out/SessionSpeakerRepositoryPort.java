package com.yoevent.event_service.domain.port.out;

import com.yoevent.event_service.domain.model.SessionSpeaker;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Output port (SPI) for SessionSpeaker persistence.
 * Implemented by the infrastructure adapter (SessionSpeakerRepositoryAdapter).
 */
public interface SessionSpeakerRepositoryPort {

    Optional<SessionSpeaker> findById(UUID id);

    List<SessionSpeaker> findAll();

    SessionSpeaker save(SessionSpeaker entity);

    void deleteById(UUID id);

    boolean existsById(UUID id);
}
