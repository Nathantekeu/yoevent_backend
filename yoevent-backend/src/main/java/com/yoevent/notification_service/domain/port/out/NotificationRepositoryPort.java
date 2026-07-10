package com.yoevent.notification_service.domain.port.out;

import com.yoevent.notification_service.domain.model.Notification;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Output port (SPI) for Notification persistence.
 * Implemented by the infrastructure adapter (NotificationRepositoryAdapter).
 */
public interface NotificationRepositoryPort {

    Optional<Notification> findById(UUID id);

    List<Notification> findAll();

    Notification save(Notification entity);

    void deleteById(UUID id);

    boolean existsById(UUID id);
}
