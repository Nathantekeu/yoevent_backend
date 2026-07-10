package com.yoevent.payment_service.application.scheduler;

import com.yoevent.payment_service.domain.model.SubscriptionPayment;
import com.yoevent.payment_service.domain.port.out.AuthServicePort;
import com.yoevent.payment_service.domain.port.out.SubscriptionPaymentRepositoryPort;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import net.javacrumbs.shedlock.spring.annotation.SchedulerLock;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.List;

@Component
@RequiredArgsConstructor
@Slf4j
public class SubscriptionExpiryScheduler {

    private final SubscriptionPaymentRepositoryPort repository;
    private final AuthServicePort authServicePort;

    @Scheduled(fixedDelay = 600000)
    @SchedulerLock(name = "SubscriptionExpiryScheduler", lockAtMostFor = "PT9M", lockAtLeastFor = "PT5M")
    public void checkExpiredSubscriptions() {
        log.info("Starting scheduled check for expired subscriptions...");
        try {
            List<SubscriptionPayment> expiredPayments =
                    repository.findByStatusAndCurrentPeriodEndBefore("ACTIVE", LocalDateTime.now());
            if (expiredPayments != null && !expiredPayments.isEmpty()) {
                log.info("Found {} expired subscriptions to process", expiredPayments.size());
                for (SubscriptionPayment payment : expiredPayments) {
                    try {
                        log.info("Expiring subscription payment ID {} for tenant {}",
                                payment.getId(), payment.getTenantId());
                        payment.setStatus("EXPIRED");
                        repository.save(payment);
                        authServicePort.downgradeTenantToFree(payment.getTenantId());
                        log.info("Successfully downgraded tenant {} to free plan in auth-service",
                                payment.getTenantId());
                    } catch (Exception e) {
                        log.error("Failed to expire subscription for tenant {}", payment.getTenantId(), e);
                    }
                }
            } else {
                log.info("No expired subscriptions found.");
            }
        } catch (Exception e) {
            log.error("Error occurred while checking expired subscriptions", e);
        }
    }
}
