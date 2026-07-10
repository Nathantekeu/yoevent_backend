package com.yoevent.event_service.application.scheduler;

import com.yoevent.event_service.infrastructure.persistence.repository.OutboxEventRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.annotation.Profile;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.support.TransactionTemplate;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Outbox relay scheduler — disabled by default in the monolith.
 * In the monolith, events are published synchronously via Spring ApplicationEventPublisher,
 * so the outbox table is not consumed. Activate with profile "kafka" if Kafka is used.
 */
@Component
@Profile("kafka")
@RequiredArgsConstructor
@Slf4j
public class OutboxRelayScheduler {

    private final OutboxEventRepository outboxRepository;
    private final KafkaTemplate<String, Object> kafkaTemplate;
    private final PlatformTransactionManager transactionManager;

    @Scheduled(fixedDelay = 5000)
    public void relayPendingEvents() {
        TransactionTemplate tx = new TransactionTemplate(transactionManager);

        List<com.yoevent.event_service.infrastructure.persistence.entity.OutboxEvent> pending =
                tx.execute(status -> outboxRepository.findPendingWithLock());
        if (pending == null || pending.isEmpty()) return;

        for (com.yoevent.event_service.infrastructure.persistence.entity.OutboxEvent event : pending) {
            try {
                kafkaTemplate.send(event.getTopic(), event.getMessageKey(), event.getPayload());
                tx.executeWithoutResult(status -> {
                    event.setStatus("PROCESSED");
                    event.setProcessedAt(LocalDateTime.now());
                    outboxRepository.save(event);
                });
            } catch (Exception e) {
                log.error("Failed to relay outbox event {}", event.getId(), e);
            }
        }
    }
}
