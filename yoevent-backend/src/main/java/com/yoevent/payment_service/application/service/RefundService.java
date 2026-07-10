package com.yoevent.payment_service.application.service;

import com.yoevent.payment_service.domain.model.Payment;
import com.yoevent.payment_service.domain.model.Refund;
import com.yoevent.payment_service.domain.port.in.RefundUseCase;
import com.yoevent.payment_service.domain.port.out.PaymentRepositoryPort;
import com.yoevent.payment_service.domain.port.out.RefundRepositoryPort;
import com.yoevent.payment_service.infrastructure.exception.BadRequestException;
import com.yoevent.payment_service.infrastructure.exception.ResourceNotFoundException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
public class RefundService implements RefundUseCase {

    private final RefundRepositoryPort repository;
    private final PaymentRepositoryPort paymentRepository;

    @Override
    public List<Refund> findAll() {
        return repository.findAll();
    }

    @Override
    public Refund findById(UUID id) {
        return repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Refund not found with id: " + id));
    }

    @Override
    public Refund save(UUID paymentId, BigDecimal amount, String reason) {
        if (paymentId == null) {
            throw new BadRequestException("Payment ID must not be null");
        }

        Payment payment = paymentRepository.findById(paymentId)
                .orElseThrow(() -> new ResourceNotFoundException("Payment not found with id: " + paymentId));
        payment = syncStripeStatus(payment);

        if (!"SUCCESSFUL".equalsIgnoreCase(payment.getStatus())) {
            throw new BadRequestException("Payment status is " + payment.getStatus() + ". Only SUCCESSFUL payments can be refunded.");
        }

        Refund refund = Refund.builder()
                .payment(payment)
                .tenantId(payment.getTenantId())
                .amount(amount)
                .reason(reason)
                .build();

        if ("stripe".equalsIgnoreCase(payment.getProvider())
                && payment.getProviderReference() != null
                && payment.getProviderReference().startsWith("pi_")) {
            processStripeRefund(payment, refund, amount);
        } else {
            refund.setStatus("SUCCESSFUL");
            refund.setProcessedAt(LocalDateTime.now());
            payment.setStatus("REFUNDED");
            paymentRepository.save(payment);
        }

        return repository.save(refund);
    }

    @Override
    public Refund update(UUID id, Refund refund) {
        repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Refund not found with id: " + id));
        refund.setRefundId(id);
        return repository.save(refund);
    }

    @Override
    public void deleteById(UUID id) {
        if (!repository.existsById(id)) {
            throw new ResourceNotFoundException("Refund not found with id: " + id);
        }
        repository.deleteById(id);
    }

    private Payment syncStripeStatus(Payment payment) {
        if ("stripe".equalsIgnoreCase(payment.getProvider())
                && "PENDING".equalsIgnoreCase(payment.getStatus())
                && payment.getProviderReference() != null
                && payment.getProviderReference().startsWith("pi_")) {
            try {
                com.stripe.model.PaymentIntent intent =
                        com.stripe.model.PaymentIntent.retrieve(payment.getProviderReference());
                if ("succeeded".equals(intent.getStatus())) {
                    payment.setStatus("SUCCESSFUL");
                    payment.setPaidAt(LocalDateTime.now());
                    return paymentRepository.save(payment);
                } else if ("canceled".equals(intent.getStatus())) {
                    payment.setStatus("FAILED");
                    return paymentRepository.save(payment);
                }
            } catch (Exception e) {
                log.error("Failed to sync PaymentIntent status before refund: {}", payment.getPaymentId(), e);
            }
        }
        return payment;
    }

    private void processStripeRefund(Payment payment, Refund refund, BigDecimal amount) {
        try {
            long refundAmountInCents = amount.multiply(new BigDecimal(100)).longValue();
            com.stripe.param.RefundCreateParams params =
                    com.stripe.param.RefundCreateParams.builder()
                            .setPaymentIntent(payment.getProviderReference())
                            .setAmount(refundAmountInCents)
                            .build();

            com.stripe.model.Refund stripeRefund = com.stripe.model.Refund.create(params);

            if ("failed".equals(stripeRefund.getStatus())) {
                refund.setStatus("FAILED");
            } else {
                refund.setStatus("SUCCESSFUL");
                refund.setProcessedAt(LocalDateTime.now());
                payment.setStatus("REFUNDED");
                paymentRepository.save(payment);
            }
        } catch (Exception e) {
            log.error("Stripe refund failed for payment: {}", payment.getPaymentId(), e);
            throw new BadRequestException("Stripe refund error: " + e.getMessage());
        }
    }
}
