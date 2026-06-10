package com.yoevent.payment_service.domain.port.out;

import com.yoevent.payment_service.domain.model.Refund;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface RefundRepositoryPort {

    Optional<Refund> findById(UUID id);

    List<Refund> findAll();

    Refund save(Refund refund);

    void deleteById(UUID id);

    boolean existsById(UUID id);

    List<Refund> findByTenantIdAndStatus(UUID tenantId, String status);
}
