package com.yoevent.ticketing_service.infrastructure.persistence.repository;

import com.yoevent.ticketing_service.infrastructure.persistence.entity.WaitlistEntry;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.UUID;

@Repository
public interface WaitlistRepository extends JpaRepository<WaitlistEntry, UUID> {
    List<WaitlistEntry> findByEventIdOrderByPositionAsc(UUID eventId);
    List<WaitlistEntry> findByUserId(UUID userId);
    long countByEventIdAndStatus(UUID eventId, String status);
    List<WaitlistEntry> findByLocationId(UUID locationId);
}
