package com.yoevent.event_service.infrastructure.persistence.repository;

import com.yoevent.event_service.infrastructure.persistence.entity.Session;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.UUID;



@Repository
public interface SessionRepository extends JpaRepository<Session, UUID> {
    List<Session> findByLocationId(UUID locationId);
    List<Session> findByTrackTrackId(UUID trackId);
}