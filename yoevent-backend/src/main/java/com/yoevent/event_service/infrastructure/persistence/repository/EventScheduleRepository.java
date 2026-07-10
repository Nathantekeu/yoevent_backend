package com.yoevent.event_service.infrastructure.persistence.repository;

import com.yoevent.event_service.infrastructure.persistence.entity.EventSchedule;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.UUID;


import java.util.List;

@Repository
public interface EventScheduleRepository extends JpaRepository<EventSchedule, UUID> {
    List<EventSchedule> findByEvent_EventId(UUID eventId);
    List<EventSchedule> findByLocationId(UUID locationId);
    List<EventSchedule> findByEvent_EventIdIn(java.util.Collection<UUID> eventIds);
}