package com.yoevent.event_service.domain.port.out;

import com.yoevent.event_service.domain.model.EventAnalytics;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Output port (SPI) for EventAnalytics persistence.
 * Implemented by the infrastructure adapter (EventAnalyticsRepositoryAdapter).
 */
public interface EventAnalyticsRepositoryPort {

    Optional<EventAnalytics> findById(UUID id);

    List<EventAnalytics> findAll();

    EventAnalytics save(EventAnalytics entity);

    void deleteById(UUID id);

    boolean existsById(UUID id);
}
