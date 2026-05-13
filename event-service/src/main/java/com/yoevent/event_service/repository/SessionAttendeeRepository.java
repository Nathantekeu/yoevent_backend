package com.yoevent.event_service.repository;

import com.yoevent.event_service.entity.SessionAttendee;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.UUID;

@Repository
public interface SessionAttendeeRepository extends JpaRepository<SessionAttendee, UUID> {
}
