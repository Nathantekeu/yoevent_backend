package com.yoevent.event_service.domain.port.out;

import com.yoevent.event_service.domain.model.Track;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Output port (SPI) for Track persistence.
 * Implemented by the infrastructure adapter (TrackRepositoryAdapter).
 */
public interface TrackRepositoryPort {

    Optional<Track> findById(UUID id);

    List<Track> findAll();

    Track save(Track entity);

    void deleteById(UUID id);

    boolean existsById(UUID id);
    List<Track> findByLocationId(UUID locationId);
}
