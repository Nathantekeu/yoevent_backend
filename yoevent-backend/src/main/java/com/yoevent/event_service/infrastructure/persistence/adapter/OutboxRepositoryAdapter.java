package com.yoevent.event_service.infrastructure.persistence.adapter;

import com.yoevent.event_service.domain.port.out.OutboxRepositoryPort;
import com.yoevent.event_service.infrastructure.persistence.entity.OutboxEvent;
import com.yoevent.event_service.infrastructure.persistence.repository.OutboxEventRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.core.env.Environment;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;

@Component
@RequiredArgsConstructor
public class OutboxRepositoryAdapter implements OutboxRepositoryPort {

    private final OutboxEventRepository outboxEventRepository;
    private final Environment environment;

    @Override
    public void enqueueEvent(String topic, String key, String payload) {
        if (java.util.Arrays.asList(environment.getActiveProfiles()).contains("kafka")) {
            outboxEventRepository.save(OutboxEvent.builder()
                    .topic(topic)
                    .messageKey(key)
                    .payload(payload)
                    .status("PENDING")
                    .createdAt(LocalDateTime.now())
                    .build());
        }
    }
}
