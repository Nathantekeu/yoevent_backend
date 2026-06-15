package com.yoevent.payment_service.application.scheduler;

import com.yoevent.payment_service.application.service.CampayService;
import com.yoevent.payment_service.domain.model.Payment;
import com.yoevent.payment_service.domain.port.out.PaymentRepositoryPort;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import net.javacrumbs.shedlock.spring.annotation.SchedulerLock;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

/**
 * Periodically polls the mobile money provider (Campay) for the final status of
 * payments that are still PENDING, transitioning them to SUCCESSFUL or FAILED.
 * This is a safety net in case the provider callback/webhook is missed.
 */
@Component
@RequiredArgsConstructor
@Slf4j
public class MobileMoneyPollScheduler {

    private final PaymentRepositoryPort paymentRepository;
    private final CampayService campayService;

    @Scheduled(fixedDelay = 120000)
    @SchedulerLock(name = "MobileMoneyPollScheduler", lockAtMostFor = "PT4M", lockAtLeastFor = "PT2M")
    @Transactional
    public void pollPendingMobileMoneyPayments() {
        List<Payment> pending = paymentRepository.findByStatus("PENDING");
        for (Payment payment : pending) {
            String provider = payment.getProvider() != null ? payment.getProvider().toLowerCase() : "";
            boolean isMobileMoney = provider.contains("campay")
                    || provider.contains("mtn")
                    || provider.contains("orange");
            if (!isMobileMoney || payment.getProviderReference() == null) {
                continue;
            }
            try {
                Map<String, Object> campayStatus =
                        campayService.getTransactionStatus(payment.getProviderReference());
                String campayState = (String) campayStatus.get("status");
                if ("SUCCESSFUL".equalsIgnoreCase(campayState)) {
                    payment.setStatus("SUCCESSFUL");
                    payment.setPaidAt(LocalDateTime.now());
                    paymentRepository.save(payment);
                    log.info("Payment {} transitioned PENDING -> SUCCESSFUL via Campay poll", payment.getPaymentId());
                } else if ("FAILED".equalsIgnoreCase(campayState)) {
                    payment.setStatus("FAILED");
                    paymentRepository.save(payment);
                    log.info("Payment {} transitioned PENDING -> FAILED via Campay poll", payment.getPaymentId());
                }
            } catch (Exception e) {
                log.warn("Could not poll Campay status for payment {}: {}",
                        payment.getPaymentId(), e.getMessage());
            }
        }
    }
}
