package com.yoevent.payment_service.infrastructure.persistence.adapter;

import com.yoevent.payment_service.domain.model.PlatformWithdrawal;
import com.yoevent.payment_service.domain.port.out.PlatformWithdrawalRepositoryPort;
import com.yoevent.payment_service.infrastructure.persistence.repository.PlatformWithdrawalRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;

@Component
@RequiredArgsConstructor
public class JpaPlatformWithdrawalRepositoryAdapter implements PlatformWithdrawalRepositoryPort {

    private final PlatformWithdrawalRepository repository;

    @Override
    public Optional<PlatformWithdrawal> findById(UUID id) {
        return repository.findById(id).map(this::toDomain);
    }

    @Override
    public List<PlatformWithdrawal> findAll() {
        return repository.findAll().stream().map(this::toDomain).collect(Collectors.toList());
    }

    @Override
    public PlatformWithdrawal save(PlatformWithdrawal withdrawal) {
        return toDomain(repository.save(toEntity(withdrawal)));
    }

    @Override
    public void deleteById(UUID id) {
        repository.deleteById(id);
    }

    @Override
    public boolean existsById(UUID id) {
        return repository.existsById(id);
    }

    @Override
    public BigDecimal sumWithdrawals() {
        BigDecimal total = repository.sumWithdrawals();
        return total != null ? total : BigDecimal.ZERO;
    }

    private PlatformWithdrawal toDomain(com.yoevent.payment_service.infrastructure.persistence.entity.PlatformWithdrawal e) {
        return PlatformWithdrawal.builder()
                .withdrawalId(e.getWithdrawalId())
                .amount(e.getAmount())
                .note(e.getNote())
                .recordedAt(e.getRecordedAt())
                .tenantId(e.getTenantId())
                .build();
    }

    private com.yoevent.payment_service.infrastructure.persistence.entity.PlatformWithdrawal toEntity(PlatformWithdrawal d) {
        return com.yoevent.payment_service.infrastructure.persistence.entity.PlatformWithdrawal.builder()
                .withdrawalId(d.getWithdrawalId())
                .amount(d.getAmount())
                .note(d.getNote())
                .recordedAt(d.getRecordedAt())
                .tenantId(d.getTenantId())
                .build();
    }
}
