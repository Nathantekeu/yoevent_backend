package com.yoevent.event_service.domain.port.out;

import com.yoevent.event_service.domain.model.Exhibitor;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Output port (SPI) for Exhibitor persistence.
 * Implemented by the infrastructure adapter (ExhibitorRepositoryAdapter).
 */
public interface ExhibitorRepositoryPort {

    Optional<Exhibitor> findById(UUID id);

    List<Exhibitor> findAll();

    Exhibitor save(Exhibitor entity);

    void deleteById(UUID id);

    boolean existsById(UUID id);
    List<Exhibitor> findByLocationId(UUID locationId);
}
