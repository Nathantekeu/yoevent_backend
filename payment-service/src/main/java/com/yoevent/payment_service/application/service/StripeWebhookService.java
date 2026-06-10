package com.yoevent.payment_service.application.service;

import com.yoevent.payment_service.domain.model.Payment;
import com.yoevent.payment_service.domain.port.in.StripeWebhookUseCase;
import com.yoevent.payment_service.domain.port.out.PaymentRepositoryPort;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
@Slf4j
public class StripeWebhookService implements StripeWebhookUseCase {

    private final PaymentRepositoryPort paymentRepository;

    @Override
    public void handlePaymentIntentSucceeded(String providerReference) {
        paymentRepository.findByProviderReference(providerReference).ifPresent(payment -> {
            payment.setStatus("SUCCESSFUL");
            payment.setPaidAt(LocalDateTime.now());
            paymentRepository.save(payment);
            log.info("Payment {} marked SUCCESSFUL via webhook", payment.getPaymentId());
        });
    }

    @Override
    public void handlePaymentIntentFailed(String providerReference) {
        paymentRepository.findByProviderReference(providerReference).ifPresent(payment -> {
            payment.setStatus("FAILED");
            paymentRepository.save(payment);
            log.info("Payment {} marked FAILED via webhook", payment.getPaymentId());
        });
    }

    @Override
    public void handlePaymentIntentCanceled(String providerReference) {
        paymentRepository.findByProviderReference(providerReference).ifPresent(payment -> {
            payment.setStatus("CANCELLED");
            paymentRepository.save(payment);
            log.info("Payment {} marked CANCELLED via webhook", payment.getPaymentId());
        });
    }
}
