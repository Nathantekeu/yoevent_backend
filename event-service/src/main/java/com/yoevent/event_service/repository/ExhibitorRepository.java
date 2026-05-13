package com.yoevent.event_service.repository;

import com.yoevent.event_service.entity.Exhibitor;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.UUID;

@Repository
public interface ExhibitorRepository extends JpaRepository<Exhibitor, UUID> {
}
