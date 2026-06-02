package com.yoevent.event_service.domain.port.out;

import com.yoevent.event_service.domain.model.SponsorshipPackage;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Output port (SPI) for SponsorshipPackage persistence.
 * Implemented by the infrastructure adapter (SponsorshipPackageRepositoryAdapter).
 */
public interface SponsorshipPackageRepositoryPort {

    Optional<SponsorshipPackage> findById(UUID id);

    List<SponsorshipPackage> findAll();

    SponsorshipPackage save(SponsorshipPackage entity);

    void deleteById(UUID id);

    boolean existsById(UUID id);
}
