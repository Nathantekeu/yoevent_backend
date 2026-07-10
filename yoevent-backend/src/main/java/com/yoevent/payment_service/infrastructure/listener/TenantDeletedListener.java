package com.yoevent.payment_service.infrastructure.listener;

import com.yoevent.events.TenantDeletedEvent;
import com.yoevent.payment_service.infrastructure.persistence.entity.SubscriptionPayment;
import com.yoevent.payment_service.infrastructure.persistence.repository.SubscriptionPaymentRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Component("paymentTenantDeletedListener")
@RequiredArgsConstructor
@Slf4j
public class TenantDeletedListener {

    private final SubscriptionPaymentRepository subscriptionPaymentRepository;

    @EventListener
    @Transactional
    public void handleTenantDeleted(TenantDeletedEvent event) {
        try {
            UUID tenantId = UUID.fromString(event.getTenantId());
            List<SubscriptionPayment> payments = subscriptionPaymentRepository.findByTenantId(tenantId);
            LocalDateTime now = LocalDateTime.now();
            payments.forEach(p -> {
                p.setStatus("CANCELLED");
                p.setCancelledAt(now);
            });
            subscriptionPaymentRepository.saveAll(payments);
            log.info("Cancelled {} subscription payments for tenant {}", payments.size(), tenantId);
        } catch (Exception e) {
            log.error("Failed to process tenant-deleted event: {}", event, e);
        }
    }
}
