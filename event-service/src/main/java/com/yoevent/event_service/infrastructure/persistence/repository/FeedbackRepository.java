package com.yoevent.event_service.infrastructure.persistence.repository;

import com.yoevent.event_service.infrastructure.persistence.entity.Feedback;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.UUID;


@Repository
public interface FeedbackRepository extends JpaRepository<Feedback, UUID> {
}