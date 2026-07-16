package com.yoevent.payment_service.application.service;

import com.yoevent.payment_service.domain.port.in.CampayWebhookUseCase;
import com.yoevent.payment_service.domain.port.in.PaymentUseCase;
import com.yoevent.payment_service.domain.port.in.SubscriptionPaymentUseCase;
import com.yoevent.payment_service.domain.port.out.PaymentRepositoryPort;
import com.yoevent.payment_service.domain.port.out.SubscriptionPaymentRepositoryPort;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
@Slf4j
public class CampayWebhookService implements CampayWebhookUseCase {

    private final PaymentRepositoryPort paymentRepository;
    private final PaymentUseCase paymentUseCase;
    private final SubscriptionPaymentRepositoryPort subscriptionPaymentRepository;
    private final SubscriptionPaymentUseCase subscriptionPaymentUseCase;

    @Override
    public void handleTransactionUpdate(String reference) {
        if (reference == null || reference.isBlank()) {
            return;
        }

        var payment = paymentRepository.findByProviderReference(reference);
        if (payment.isPresent()) {
            paymentUseCase.checkMobileMoneyStatus(payment.get().getPaymentId());
            log.info("Campay webhook: re-checked payment {} for reference {}", payment.get().getPaymentId(), reference);
            return;
        }

        var subscription = subscriptionPaymentRepository.findByProviderReference(reference);
        if (subscription.isPresent()) {
            subscriptionPaymentUseCase.checkMobileMoneyStatus(subscription.get().getId());
            log.info("Campay webhook: re-checked subscription {} for reference {}", subscription.get().getId(), reference);
            return;
        }

        log.warn("Campay webhook: no payment or subscription found for reference {}", reference);
    }
}
