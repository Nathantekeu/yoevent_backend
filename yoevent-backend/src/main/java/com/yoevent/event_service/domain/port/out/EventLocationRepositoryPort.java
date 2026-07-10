package com.yoevent.event_service.domain.port.out;

import com.yoevent.event_service.domain.model.EventLocation;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Output port (SPI) for EventLocation persistence.
 * Implemented by the infrastructure adapter (EventLocationRepositoryAdapter).
 */
public interface EventLocationRepositoryPort {

    Optional<EventLocation> findById(UUID id);

    List<EventLocation> findAll();

    EventLocation save(EventLocation entity);

    void deleteById(UUID id);

    boolean existsById(UUID id);

    List<EventLocation> findWithinRadius(double lat, double lon, double radiusMeters);

    void syncGeoPoint(UUID locationId, double lat, double lon);
}
