package com.yoevent.event_service.infrastructure.persistence.repository;

import com.yoevent.event_service.infrastructure.persistence.entity.EventAnalytics;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.Optional;
import java.util.UUID;


@Repository
public interface EventAnalyticsRepository extends JpaRepository<EventAnalytics, UUID> {
    Optional<EventAnalytics> findFirstByEvent_EventId(UUID eventId);
}