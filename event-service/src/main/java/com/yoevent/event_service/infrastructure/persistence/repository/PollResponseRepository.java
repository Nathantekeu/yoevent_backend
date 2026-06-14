package com.yoevent.event_service.infrastructure.persistence.repository;

import com.yoevent.event_service.infrastructure.persistence.entity.PollResponse;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.UUID;


@Repository
public interface PollResponseRepository extends JpaRepository<PollResponse, UUID> {
    boolean existsByPoll_PollIdAndUserId(UUID pollId, UUID userId);
}