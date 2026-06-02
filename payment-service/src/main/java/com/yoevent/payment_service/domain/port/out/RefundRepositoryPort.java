package com.yoevent.payment_service.domain.port.out;

import com.yoevent.payment_service.domain.model.Refund;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Output port (SPI) for Refund persistence.
 * Implemented by the infrastructure adapter (RefundRepositoryAdapter).
 */
public interface RefundRepositoryPort {

    Optional<Refund> findById(UUID id);

    List<Refund> findAll();

    Refund save(Refund entity);

    void deleteById(UUID id);

    boolean existsById(UUID id);
}
