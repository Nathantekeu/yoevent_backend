package com.yoevent.ticketing_service.infrastructure.persistence.repository;

import com.yoevent.ticketing_service.infrastructure.persistence.entity.Registration;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.UUID;


@Repository
public interface RegistrationRepository extends JpaRepository<Registration, UUID> {
    long countByEventId(UUID eventId);
    List<Registration> findByEventId(UUID eventId);
    List<Registration> findByTenantId(UUID tenantId);
    List<Registration> findByUserId(UUID userId);
    List<Registration> findByLocationId(UUID locationId);
    boolean existsByUserIdAndEventId(UUID userId, UUID eventId);
}