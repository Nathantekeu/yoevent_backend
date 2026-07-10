package com.yoevent.event_service.infrastructure.persistence.repository;

import com.yoevent.event_service.infrastructure.persistence.entity.EventCategory;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.UUID;


@Repository
public interface EventCategoryRepository extends JpaRepository<EventCategory, UUID> {
}