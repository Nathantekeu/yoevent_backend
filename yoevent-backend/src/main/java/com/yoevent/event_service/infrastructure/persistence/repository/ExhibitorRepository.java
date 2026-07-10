package com.yoevent.event_service.infrastructure.persistence.repository;

import com.yoevent.event_service.infrastructure.persistence.entity.Exhibitor;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.UUID;



@Repository
public interface ExhibitorRepository extends JpaRepository<Exhibitor, UUID> {
    List<Exhibitor> findByLocationId(UUID locationId);
}