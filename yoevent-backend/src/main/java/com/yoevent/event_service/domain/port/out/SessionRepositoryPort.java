package com.yoevent.event_service.domain.port.out;

import com.yoevent.event_service.domain.model.Session;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Output port (SPI) for Session persistence.
 * Implemented by the infrastructure adapter (SessionRepositoryAdapter).
 */
public interface SessionRepositoryPort {

    Optional<Session> findById(UUID id);

    List<Session> findAll();

    Session save(Session entity);

    void deleteById(UUID id);

    boolean existsById(UUID id);
    List<Session> findByLocationId(UUID locationId);
    List<Session> findByTrackId(UUID trackId);
}
