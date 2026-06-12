package com.yoevent.event_service.infrastructure.persistence.repository;

import com.yoevent.event_service.infrastructure.persistence.entity.EventResource;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.UUID;

@Repository
public interface EventResourceRepository extends JpaRepository<EventResource, UUID> {
    List<EventResource> findByEventEventId(UUID eventId);
    List<EventResource> findByLocationId(UUID locationId);
}
