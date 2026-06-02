package com.yoevent.event_service.domain.port.out;

import com.yoevent.event_service.domain.model.SessionAttendee;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Output port (SPI) for SessionAttendee persistence.
 * Implemented by the infrastructure adapter (SessionAttendeeRepositoryAdapter).
 */
public interface SessionAttendeeRepositoryPort {

    Optional<SessionAttendee> findById(UUID id);

    List<SessionAttendee> findAll();

    SessionAttendee save(SessionAttendee entity);

    void deleteById(UUID id);

    boolean existsById(UUID id);
}
