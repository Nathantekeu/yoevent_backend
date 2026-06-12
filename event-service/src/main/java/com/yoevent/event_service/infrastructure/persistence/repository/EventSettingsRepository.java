package com.yoevent.event_service.infrastructure.persistence.repository;

import com.yoevent.event_service.infrastructure.persistence.entity.EventSettings;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface EventSettingsRepository extends JpaRepository<EventSettings, UUID> {
    Optional<EventSettings> findByEventEventId(UUID eventId);
}