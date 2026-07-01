package com.yoevent.ticketing_service.domain.port.out;

import com.yoevent.ticketing_service.domain.model.Registration;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface RegistrationRepositoryPort {

    Optional<Registration> findById(UUID id);

    List<Registration> findAll();

    Registration save(Registration registration);

    void deleteById(UUID id);

    boolean existsById(UUID id);

    long countByEventId(UUID eventId);

    List<Registration> findByEventId(UUID eventId);

    List<Registration> findByTenantId(UUID tenantId);

    List<Registration> findByUserId(UUID userId);
    List<Registration> findByLocationId(UUID locationId);
    boolean existsByUserIdAndEventId(UUID userId, UUID eventId);
}
