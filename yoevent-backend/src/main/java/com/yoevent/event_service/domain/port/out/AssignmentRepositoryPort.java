package com.yoevent.event_service.domain.port.out;

import com.yoevent.event_service.domain.model.Assignment;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface AssignmentRepositoryPort {
    Optional<Assignment> findById(UUID id);
    List<Assignment> findAll();
    List<Assignment> findByEventId(UUID eventId);
    List<Assignment> findBySessionId(UUID sessionId);
    List<Assignment> findByLocationId(UUID locationId);
    Assignment save(Assignment entity);
    void deleteById(UUID id);
    boolean existsById(UUID id);
}
