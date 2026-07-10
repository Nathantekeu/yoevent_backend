package com.yoevent.event_service.domain.port.out;

import com.yoevent.event_service.domain.model.Networking;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Output port (SPI) for Networking persistence.
 * Implemented by the infrastructure adapter (NetworkingRepositoryAdapter).
 */
public interface NetworkingRepositoryPort {

    Optional<Networking> findById(UUID id);

    List<Networking> findAll();

    Networking save(Networking entity);

    void deleteById(UUID id);

    boolean existsById(UUID id);
}
