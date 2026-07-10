package com.yoevent.payment_service.infrastructure.persistence.adapter;

import com.yoevent.payment_service.domain.model.TenantWithdrawal;
import com.yoevent.payment_service.domain.port.out.TenantWithdrawalRepositoryPort;
import com.yoevent.payment_service.infrastructure.persistence.repository.TenantWithdrawalRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;

@Component
@RequiredArgsConstructor
public class JpaTenantWithdrawalRepositoryAdapter implements TenantWithdrawalRepositoryPort {

    private final TenantWithdrawalRepository repository;

    @Override
    public Optional<TenantWithdrawal> findById(UUID id) {
        return repository.findById(id).map(this::toDomain);
    }

    @Override
    public List<TenantWithdrawal> findAll() {
        return repository.findAll().stream().map(this::toDomain).collect(Collectors.toList());
    }

    @Override
    public TenantWithdrawal save(TenantWithdrawal withdrawal) {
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
    public List<TenantWithdrawal> findByTenantId(UUID tenantId) {
        return repository.findByTenantId(tenantId).stream().map(this::toDomain).collect(Collectors.toList());
    }

    @Override
    public List<TenantWithdrawal> findByTenantIdAndStatus(UUID tenantId, String status) {
        return repository.findByTenantIdAndStatus(tenantId, status).stream()
                .map(this::toDomain).collect(Collectors.toList());
    }

    private TenantWithdrawal toDomain(com.yoevent.payment_service.infrastructure.persistence.entity.TenantWithdrawal e) {
        return TenantWithdrawal.builder()
                .withdrawalId(e.getWithdrawalId())
                .tenantId(e.getTenantId())
                .amount(e.getAmount())
                .currency(e.getCurrency())
                .provider(e.getProvider())
                .status(e.getStatus())
                .providerReference(e.getProviderReference())
                .createdAt(e.getCreatedAt())
                .build();
    }

    private com.yoevent.payment_service.infrastructure.persistence.entity.TenantWithdrawal toEntity(TenantWithdrawal d) {
        return com.yoevent.payment_service.infrastructure.persistence.entity.TenantWithdrawal.builder()
                .withdrawalId(d.getWithdrawalId())
                .tenantId(d.getTenantId())
                .amount(d.getAmount())
                .currency(d.getCurrency())
                .provider(d.getProvider())
                .status(d.getStatus())
                .providerReference(d.getProviderReference())
                .createdAt(d.getCreatedAt())
                .build();
    }
}
