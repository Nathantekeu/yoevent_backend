package com.yoevent.ticketing_service.domain.port.out;

import com.yoevent.ticketing_service.domain.model.Registration;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Output port (SPI) for Registration persistence.
 * Implemented by the infrastructure adapter (RegistrationRepositoryAdapter).
 */
public interface RegistrationRepositoryPort {

    Optional<Registration> findById(UUID id);

    List<Registration> findAll();

    Registration save(Registration entity);

    void deleteById(UUID id);

    boolean existsById(UUID id);
}
