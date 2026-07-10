package com.yoevent.event_service.infrastructure.persistence.repository;

import com.yoevent.event_service.infrastructure.persistence.entity.VolunteerOpening;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.UUID;
import java.util.List;

@Repository
public interface VolunteerOpeningRepository extends JpaRepository<VolunteerOpening, UUID> {
    List<VolunteerOpening> findByEventEventId(UUID eventId);
}
