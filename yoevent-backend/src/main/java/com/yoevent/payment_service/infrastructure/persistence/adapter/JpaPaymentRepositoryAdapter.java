package com.yoevent.payment_service.infrastructure.persistence.adapter;

import com.yoevent.payment_service.domain.model.Payment;
import com.yoevent.payment_service.domain.port.out.PaymentRepositoryPort;
import com.yoevent.payment_service.infrastructure.persistence.repository.PaymentRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;

@Component
@RequiredArgsConstructor
public class JpaPaymentRepositoryAdapter implements PaymentRepositoryPort {

    private final PaymentRepository repository;

    @Override
    public Optional<Payment> findById(UUID id) {
        return repository.findById(id).map(this::toDomain);
    }

    @Override
    public List<Payment> findAll() {
        return repository.findAll().stream().map(this::toDomain).collect(Collectors.toList());
    }

    @Override
    public Payment save(Payment payment) {
        return toDomain(repository.save(toEntity(payment)));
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
    public Optional<Payment> findByProviderReference(String providerReference) {
        return repository.findByProviderReference(providerReference).map(this::toDomain);
    }

    @Override
    public List<Payment> findByOrderId(UUID orderId) {
        return repository.findByOrderId(orderId).stream().map(this::toDomain).collect(Collectors.toList());
    }

    @Override
    public List<Payment> findByTenantId(UUID tenantId) {
        return repository.findByTenantId(tenantId).stream().map(this::toDomain).collect(Collectors.toList());
    }

    @Override
    public List<Payment> findByUserId(UUID userId) {
        return repository.findByUserId(userId).stream().map(this::toDomain).collect(Collectors.toList());
    }

    @Override
    public List<Payment> findByTenantIdAndStatusIn(UUID tenantId, List<String> statuses) {
        return repository.findByTenantIdAndStatusIn(tenantId, statuses).stream()
                .map(this::toDomain).collect(Collectors.toList());
    }

    @Override
    public List<Payment> findByStatus(String status) {
        return repository.findByStatus(status).stream().map(this::toDomain).collect(Collectors.toList());
    }

    private Payment toDomain(com.yoevent.payment_service.infrastructure.persistence.entity.Payment e) {
        return Payment.builder()
                .paymentId(e.getPaymentId())
                .orderId(e.getOrderId())
                .tenantId(e.getTenantId())
                .amount(e.getAmount())
                .currency(e.getCurrency())
                .method(e.getMethod())
                .provider(e.getProvider())
                .providerReference(e.getProviderReference())
                .status(e.getStatus())
                .paidAt(e.getPaidAt())
                .userId(e.getUserId())
                .eventId(e.getEventId())
                .version(e.getVersion())
                .build();
    }

    private com.yoevent.payment_service.infrastructure.persistence.entity.Payment toEntity(Payment d) {
        return com.yoevent.payment_service.infrastructure.persistence.entity.Payment.builder()
                .paymentId(d.getPaymentId())
                .orderId(d.getOrderId())
                .tenantId(d.getTenantId())
                .amount(d.getAmount())
                .currency(d.getCurrency())
                .method(d.getMethod())
                .provider(d.getProvider())
                .providerReference(d.getProviderReference())
                .status(d.getStatus())
                .paidAt(d.getPaidAt())
                .userId(d.getUserId())
                .eventId(d.getEventId())
                .version(d.getVersion())
                .build();
    }
}
