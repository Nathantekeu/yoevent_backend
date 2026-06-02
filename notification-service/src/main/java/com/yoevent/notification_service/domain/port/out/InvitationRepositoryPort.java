package com.yoevent.notification_service.domain.port.out;

import com.yoevent.notification_service.domain.model.Invitation;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Output port (SPI) for Invitation persistence.
 * Implemented by the infrastructure adapter (InvitationRepositoryAdapter).
 */
public interface InvitationRepositoryPort {

    Optional<Invitation> findById(UUID id);

    List<Invitation> findAll();

    Invitation save(Invitation entity);

    void deleteById(UUID id);

    boolean existsById(UUID id);
}
