package com.yoevent.ticketing_service.domain.port.in;

import com.yoevent.ticketing_service.domain.model.Registration;

import java.util.List;
import java.util.UUID;

public interface RegistrationUseCase {

    List<Registration> findAll();

    Registration findById(UUID id);

    List<Registration> findByTenantId(UUID tenantId);

    List<Registration> findByUserId(UUID userId);

    List<Registration> findByEventId(UUID eventId);

    Registration save(Registration registration, String planTier);

    Registration update(UUID id, Registration registration);

    void deleteById(UUID id);

    Registration checkIn(UUID id);
    List<Registration> findByLocationId(UUID locationId);
    boolean existsByUserIdAndEventId(UUID userId, UUID eventId);
}
