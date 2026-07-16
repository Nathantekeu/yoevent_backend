package com.yoevent.event_service.domain.port.out;

import com.yoevent.event_service.domain.model.EventParticipant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface EventParticipantRepositoryPort {
    Optional<EventParticipant> findById(UUID id);
    List<EventParticipant> findAll();
    List<EventParticipant> findByEventId(UUID eventId);
    List<EventParticipant> findByEventIdAndRoleName(UUID eventId, String roleName);
    Optional<EventParticipant> findByEventIdAndPersonIdAndRoleId(UUID eventId, UUID personId, UUID roleId);
    EventParticipant save(EventParticipant entity);
    void deleteById(UUID id);
    boolean existsById(UUID id);
}
