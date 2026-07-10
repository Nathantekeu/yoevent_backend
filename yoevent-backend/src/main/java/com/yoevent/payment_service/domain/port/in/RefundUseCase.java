package com.yoevent.payment_service.domain.port.in;

import com.yoevent.payment_service.domain.model.Refund;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

public interface RefundUseCase {

    List<Refund> findAll();

    Refund findById(UUID id);

    Refund save(UUID paymentId, BigDecimal amount, String reason);

    Refund update(UUID id, Refund refund);

    void deleteById(UUID id);
}
