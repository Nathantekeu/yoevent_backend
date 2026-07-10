package com.yoevent.payment_service.application.scheduler;

import com.yoevent.payment_service.domain.model.SubscriptionPayment;
import com.yoevent.payment_service.domain.port.in.SubscriptionPaymentUseCase;
import com.yoevent.payment_service.domain.port.out.SubscriptionPaymentRepositoryPort;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import net.javacrumbs.shedlock.spring.annotation.SchedulerLock;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * Periodically polls Campay for the final status of plan subscriptions still PENDING
 * on Mobile Money, activating the tenant's plan once payment confirms. Safety net in
 * case the user never returns to the checkout modal to trigger a status check.
 */
@Component
@RequiredArgsConstructor
@Slf4j
public class SubscriptionMobileMoneyPollScheduler {

    private final SubscriptionPaymentRepositoryPort subscriptionRepository;
    private final SubscriptionPaymentUseCase subscriptionPaymentUseCase;

    @Scheduled(fixedDelay = 120000)
    @SchedulerLock(name = "SubscriptionMobileMoneyPollScheduler", lockAtMostFor = "PT4M", lockAtLeastFor = "PT2M")
    @Transactional
    public void pollPendingMobileMoneySubscriptions() {
        List<SubscriptionPayment> pending = subscriptionRepository.findByStatus("PENDING");
        for (SubscriptionPayment subscription : pending) {
            if (subscription.getProviderReference() == null) {
                continue;
            }
            try {
                subscriptionPaymentUseCase.checkMobileMoneyStatus(subscription.getId());
            } catch (Exception e) {
                log.warn("Could not poll Campay status for subscription {}: {}", subscription.getId(), e.getMessage());
            }
        }
    }
}
