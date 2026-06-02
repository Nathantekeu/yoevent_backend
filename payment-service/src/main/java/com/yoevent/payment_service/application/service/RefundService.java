package com.yoevent.payment_service.application.service;

import com.yoevent.payment_service.infrastructure.web.dto.RefundRequest;
import com.yoevent.payment_service.infrastructure.web.dto.RefundResponse;
import com.yoevent.payment_service.infrastructure.persistence.entity.Payment;
import com.yoevent.payment_service.infrastructure.persistence.entity.Refund;
import com.yoevent.payment_service.infrastructure.web.mapper.RefundMapper;
import com.yoevent.payment_service.infrastructure.persistence.repository.RefundRepository;
import com.yoevent.payment_service.infrastructure.persistence.repository.PaymentRepository;
import com.yoevent.payment_service.infrastructure.exception.ResourceNotFoundException;
import com.yoevent.payment_service.infrastructure.exception.BadRequestException;
import org.springframework.stereotype.Service;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;



@Service
@RequiredArgsConstructor
@Slf4j
public class RefundService {

    private final RefundRepository repository;
    private final PaymentRepository payment_repository;

    public List<RefundResponse> findAll() {
        return repository.findAll().stream()
                .map(RefundMapper::toDto)
                .collect(Collectors.toList());
    }

    public RefundResponse findById(UUID id) {
        Refund entity = repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Refund not found with id: " + id));
        return RefundMapper.toDto(entity);
    }

    public RefundResponse save(RefundRequest request) {
        if (request.getPaymentId() == null) {
            throw new BadRequestException("Payment ID must not be null");
        }

        Payment payment = payment_repository.findById(request.getPaymentId())
                .orElseThrow(() -> new ResourceNotFoundException("Payment not found with id: " + request.getPaymentId()));

        // Sync payment status with Stripe if still PENDING
        if ("stripe".equalsIgnoreCase(payment.getProvider()) &&
                "PENDING".equalsIgnoreCase(payment.getStatus()) &&
                payment.getProviderReference() != null &&
                payment.getProviderReference().startsWith("pi_")) {
            try {
                com.stripe.model.PaymentIntent intent = com.stripe.model.PaymentIntent.retrieve(payment.getProviderReference());
                if ("succeeded".equals(intent.getStatus())) {
                    payment.setStatus("SUCCESSFUL");
                    payment.setPaidAt(java.time.LocalDateTime.now());
                    payment = payment_repository.save(payment);
                } else if ("canceled".equals(intent.getStatus())) {
                    payment.setStatus("FAILED");
                    payment = payment_repository.save(payment);
                }
            } catch (Exception e) {
                log.error("Failed to sync PaymentIntent status before refund: {}", payment.getPaymentId(), e);
            }
        }

        if (!"SUCCESSFUL".equalsIgnoreCase(payment.getStatus())) {
            throw new BadRequestException("Payment status is " + payment.getStatus() + ". Only SUCCESSFUL payments can be refunded.");
        }

        Refund entity = RefundMapper.toEntity(request);
        entity.setPayment(payment);

        if ("stripe".equalsIgnoreCase(payment.getProvider()) &&
                payment.getProviderReference() != null &&
                payment.getProviderReference().startsWith("pi_")) {
            try {
                long refund_amount_in_cents = request.getAmount().multiply(new BigDecimal(100)).longValue();
                com.stripe.param.RefundCreateParams params =
                    com.stripe.param.RefundCreateParams.builder()
                        .setPaymentIntent(payment.getProviderReference())
                        .setAmount(refund_amount_in_cents)
                        .build();

                com.stripe.model.Refund stripe_refund = com.stripe.model.Refund.create(params);

                if ("failed".equals(stripe_refund.getStatus())) {
                    entity.setStatus("FAILED");
                } else {
                    entity.setStatus("SUCCESSFUL");
                    entity.setProcessedAt(java.time.LocalDateTime.now());
                    payment.setStatus("REFUNDED");
                    payment_repository.save(payment);
                }
            } catch (Exception e) {
                log.error("Stripe refund failed for payment: {}", payment.getPaymentId(), e);
                throw new BadRequestException("Stripe refund error: " + e.getMessage());
            }
        } else {
            // Non-Stripe provider — mark refunded in DB only
            entity.setStatus("SUCCESSFUL");
            entity.setProcessedAt(java.time.LocalDateTime.now());
            payment.setStatus("REFUNDED");
            payment_repository.save(payment);
        }

        Refund saved_entity = repository.save(entity);
        return RefundMapper.toDto(saved_entity);
    }

    public RefundResponse update(UUID id, RefundRequest request) {
        Refund existing = repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Refund not found with id: " + id));
        
        Refund updated_entity = RefundMapper.toEntity(request);
        updated_entity.setRefundId(id);
        
        return RefundMapper.toDto(repository.save(updated_entity));
    }

    public void deleteById(UUID id) {
        if (!repository.existsById(id)) {
            throw new ResourceNotFoundException("Refund not found with id: " + id);
        }
        repository.deleteById(id);
    }
}