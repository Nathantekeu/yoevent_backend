package com.yoevent.event_service.infrastructure.persistence.repository;

import com.yoevent.event_service.infrastructure.persistence.entity.Feedback;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import java.util.UUID;


@Repository
public interface FeedbackRepository extends JpaRepository<Feedback, UUID> {

    @Query("SELECT AVG(f.rating) FROM Feedback f WHERE f.event.eventId = :eventId AND f.rating IS NOT NULL")
    Double averageRatingByEventId(@Param("eventId") UUID eventId);
}