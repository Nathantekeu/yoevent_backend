package com.yoevent.event_service.domain.port.out;

import com.yoevent.event_service.domain.model.Sponsor;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Output port (SPI) for Sponsor persistence.
 * Implemented by the infrastructure adapter (SponsorRepositoryAdapter).
 */
public interface SponsorRepositoryPort {

    Optional<Sponsor> findById(UUID id);

    List<Sponsor> findAll();

    Sponsor save(Sponsor entity);

    void deleteById(UUID id);

    boolean existsById(UUID id);
}
