package com.yoevent.event_service.infrastructure.persistence.repository;

import com.yoevent.event_service.infrastructure.persistence.entity.SavedEvent;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;
import java.util.UUID;



@Repository
public interface SavedEventRepository extends JpaRepository<SavedEvent, UUID> {
    List<SavedEvent> findByUserId(UUID userId);
    Optional<SavedEvent> findByUserIdAndEvent_EventId(UUID userId, UUID eventId);
    boolean existsByUserIdAndEvent_EventId(UUID userId, UUID eventId);
    void deleteByTenantId(UUID tenantId);
}