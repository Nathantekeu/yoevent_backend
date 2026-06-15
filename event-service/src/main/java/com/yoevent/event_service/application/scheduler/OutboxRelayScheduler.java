package com.yoevent.event_service.application.scheduler;

import com.yoevent.event_service.infrastructure.persistence.entity.OutboxEvent;
import com.yoevent.event_service.infrastructure.persistence.repository.OutboxEventRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.support.TransactionTemplate;

import java.time.LocalDateTime;
import java.util.List;

@Component
@RequiredArgsConstructor
@Slf4j
public class OutboxRelayScheduler {

    private final OutboxEventRepository outboxRepository;
    private final KafkaTemplate<String, Object> kafkaTemplate;
    private final PlatformTransactionManager transactionManager;

    @Scheduled(fixedDelay = 5000)
    public void relayPendingEvents() {
        TransactionTemplate tx = new TransactionTemplate(transactionManager);

        // Fetch and lock events in a short transaction — DB connection released before Kafka send
        List<OutboxEvent> pending = tx.execute(status -> outboxRepository.findPendingWithLock());
        if (pending == null || pending.isEmpty()) return;

        for (OutboxEvent event : pending) {
            try {
                kafkaTemplate.send(event.getTopic(), event.getMessageKey(), event.getPayload());
                // Mark processed in its own short transaction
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
