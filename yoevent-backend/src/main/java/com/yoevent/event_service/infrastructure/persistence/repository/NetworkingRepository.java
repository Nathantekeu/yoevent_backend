package com.yoevent.event_service.infrastructure.persistence.repository;

import com.yoevent.event_service.infrastructure.persistence.entity.Networking;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.UUID;


@Repository
public interface NetworkingRepository extends JpaRepository<Networking, UUID> {
}