package com.yoevent.notification_service.domain.port.out;

import com.yoevent.notification_service.domain.model.AuditLog;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Output port (SPI) for AuditLog persistence.
 * Implemented by the infrastructure adapter (AuditLogRepositoryAdapter).
 */
public interface AuditLogRepositoryPort {

    Optional<AuditLog> findById(UUID id);

    List<AuditLog> findAll();

    AuditLog save(AuditLog entity);

    void deleteById(UUID id);

    boolean existsById(UUID id);
}
