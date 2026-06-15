package com.yoevent.payment_service.infrastructure.listener;

import com.yoevent.events.EventJsonMapper;
import com.yoevent.events.KafkaTopics;
import com.yoevent.events.TenantDeletedEvent;
import com.yoevent.payment_service.infrastructure.persistence.entity.SubscriptionPayment;
import com.yoevent.payment_service.infrastructure.persistence.repository.SubscriptionPaymentRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Component
@RequiredArgsConstructor
@Slf4j
public class TenantDeletedListener {

    private final SubscriptionPaymentRepository subscriptionPaymentRepository;

    @KafkaListener(topics = KafkaTopics.TENANT_DELETED, groupId = "payment-service-group")
    @Transactional
    public void handleTenantDeleted(String payload) {
        try {
            TenantDeletedEvent event = EventJsonMapper.fromJson(payload, TenantDeletedEvent.class);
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
            log.error("Failed to process tenant-deleted payload: {}", payload, e);
        }
    }
}
