package com.yoevent.payment_service.domain.port.out;

import com.yoevent.payment_service.domain.model.PlatformWithdrawal;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface PlatformWithdrawalRepositoryPort {

    Optional<PlatformWithdrawal> findById(UUID id);

    List<PlatformWithdrawal> findAll();

    PlatformWithdrawal save(PlatformWithdrawal withdrawal);

    void deleteById(UUID id);

    boolean existsById(UUID id);

    BigDecimal sumWithdrawals();
}
