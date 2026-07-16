package com.yoevent.payment_service.infrastructure.persistence.adapter;

import com.yoevent.payment_service.domain.model.Payment;
import com.yoevent.payment_service.domain.model.Refund;
import com.yoevent.payment_service.domain.port.out.RefundRepositoryPort;
import com.yoevent.payment_service.infrastructure.persistence.repository.RefundRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;

@Component
@RequiredArgsConstructor
public class JpaRefundRepositoryAdapter implements RefundRepositoryPort {

    private final RefundRepository repository;

    @Override
    public Optional<Refund> findById(UUID id) {
        return repository.findById(id).map(this::toDomain);
    }

    @Override
    public List<Refund> findAll() {
        return repository.findAll().stream().map(this::toDomain).collect(Collectors.toList());
    }

    @Override
    public Refund save(Refund refund) {
        return toDomain(repository.save(toEntity(refund)));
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
    public List<Refund> findByTenantIdAndStatus(UUID tenantId, String status) {
        return repository.findByTenantIdAndStatus(tenantId, status).stream()
                .map(this::toDomain).collect(Collectors.toList());
    }

    private Refund toDomain(com.yoevent.payment_service.infrastructure.persistence.entity.Refund e) {
        Payment payment = null;
        if (e.getPayment() != null) {
            payment = Payment.builder()
                    .paymentId(e.getPayment().getPaymentId())
                    .tenantId(e.getPayment().getTenantId())
                    .provider(e.getPayment().getProvider())
                    .providerReference(e.getPayment().getProviderReference())
                    .status(e.getPayment().getStatus())
                    .build();
        }
        return Refund.builder()
                .refundId(e.getRefundId())
                .tenantId(e.getTenantId())
                .payment(payment)
                .amount(e.getAmount())
                .reason(e.getReason())
                .status(e.getStatus())
                .processedAt(e.getProcessedAt())
                .userId(e.getUserId())
                .build();
    }

    private com.yoevent.payment_service.infrastructure.persistence.entity.Refund toEntity(Refund d) {
        com.yoevent.payment_service.infrastructure.persistence.entity.Payment payment = null;
        if (d.getPayment() != null && d.getPayment().getPaymentId() != null) {
            payment = new com.yoevent.payment_service.infrastructure.persistence.entity.Payment();
            payment.setPaymentId(d.getPayment().getPaymentId());
            if (d.getPayment().getTenantId() != null) payment.setTenantId(d.getPayment().getTenantId());
            if (d.getPayment().getProvider() != null) payment.setProvider(d.getPayment().getProvider());
            if (d.getPayment().getProviderReference() != null) payment.setProviderReference(d.getPayment().getProviderReference());
            if (d.getPayment().getStatus() != null) payment.setStatus(d.getPayment().getStatus());
        }
        return com.yoevent.payment_service.infrastructure.persistence.entity.Refund.builder()
                .refundId(d.getRefundId())
                .tenantId(d.getTenantId())
                .payment(payment)
                .amount(d.getAmount())
                .reason(d.getReason())
                .status(d.getStatus())
                .processedAt(d.getProcessedAt())
                .userId(d.getUserId())
                .build();
    }
}
