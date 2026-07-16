package com.yoevent.event_service.infrastructure.persistence.repository;

import com.yoevent.event_service.infrastructure.persistence.entity.EventParticipant;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface EventParticipantRepository extends JpaRepository<EventParticipant, UUID> {
    List<EventParticipant> findByEventEventId(UUID eventId);
    List<EventParticipant> findByEventEventIdAndRoleName(UUID eventId, String roleName);
    Optional<EventParticipant> findByEventEventIdAndPersonIdAndRoleId(UUID eventId, UUID personId, UUID roleId);
}
