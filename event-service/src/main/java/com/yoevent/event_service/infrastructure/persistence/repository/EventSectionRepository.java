package com.yoevent.event_service.infrastructure.persistence.repository;

import com.yoevent.event_service.infrastructure.persistence.entity.EventSection;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.UUID;

@Repository
public interface EventSectionRepository extends JpaRepository<EventSection, UUID> {
    List<EventSection> findByEvent_EventId(UUID eventId);
    List<EventSection> findByEvent_EventIdIn(java.util.Collection<UUID> eventIds);
}
