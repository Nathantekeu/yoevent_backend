package com.yoevent.event_service.domain.port.out;

import com.yoevent.event_service.domain.model.Announcement;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Output port (SPI) for Announcement persistence.
 * Implemented by the infrastructure adapter (AnnouncementRepositoryAdapter).
 */
public interface AnnouncementRepositoryPort {

    Optional<Announcement> findById(UUID id);

    List<Announcement> findAll();

    Announcement save(Announcement entity);

    void deleteById(UUID id);

    boolean existsById(UUID id);
}
