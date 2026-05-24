package com.yoevent.payment_service.service;

import com.yoevent.payment_service.dto.RefundRequest;
import com.yoevent.payment_service.dto.RefundResponse;
import com.yoevent.payment_service.entity.Payment;
import com.yoevent.payment_service.entity.Refund;
import com.yoevent.payment_service.mapper.RefundMapper;
import com.yoevent.payment_service.repository.RefundRepository;
import com.yoevent.payment_service.repository.PaymentRepository;
import com.yoevent.payment_service.exception.ResourceNotFoundException;
import com.yoevent.payment_service.exception.BadRequestException;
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
    private final PaymentRepository paymentRepository;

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

        Payment payment = paymentRepository.findById(request.getPaymentId())
                .orElseThrow(() -> new ResourceNotFoundException("Payment not found with id: " + request.getPaymentId()));

        Refund entity = RefundMapper.toEntity(request);
        entity.setPayment(payment);

        if ("stripe".equalsIgnoreCase(payment.getProvider())) {
            if (payment.getProviderReference() == null || payment.getProviderReference().trim().isEmpty()) {
                throw new BadRequestException("Cannot refund Stripe payment without a valid provider reference");
            }
            try {
                long refundAmountInCents = request.getAmount().multiply(new BigDecimal(100)).longValue();
                com.stripe.param.RefundCreateParams params =
                    com.stripe.param.RefundCreateParams.builder()
                        .setPaymentIntent(payment.getProviderReference())
                        .setAmount(refundAmountInCents)
                        .build();

                com.stripe.model.Refund stripeRefund = com.stripe.model.Refund.create(params);
                
                if ("failed".equals(stripeRefund.getStatus())) {
                    entity.setStatus("FAILED");
                } else {
                    entity.setStatus("SUCCESSFUL");
                    entity.setProcessedAt(java.time.LocalDateTime.now());
                    
                    // Mark payment as refunded
                    payment.setStatus("REFUNDED");
                    paymentRepository.save(payment);
                }
            } catch (Exception e) {
                log.error("Stripe refund failed for payment: {}", payment.getPaymentId(), e);
                throw new BadRequestException("Stripe refund error: " + e.getMessage());
            }
        } else {
            // Mock or other payment provider refund
            entity.setStatus(request.getStatus() != null ? request.getStatus() : "SUCCESSFUL");
            entity.setProcessedAt(request.getProcessedAt() != null ? request.getProcessedAt() : java.time.LocalDateTime.now());
        }

        Refund savedEntity = repository.save(entity);
        return RefundMapper.toDto(savedEntity);
    }

    public RefundResponse update(UUID id, RefundRequest request) {
        Refund existing = repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Refund not found with id: " + id));
        
        Refund updatedEntity = RefundMapper.toEntity(request);
        updatedEntity.setRefundId(id);
        
        return RefundMapper.toDto(repository.save(updatedEntity));
    }

    public void deleteById(UUID id) {
        if (!repository.existsById(id)) {
            throw new ResourceNotFoundException("Refund not found with id: " + id);
        }
        repository.deleteById(id);
    }
}
