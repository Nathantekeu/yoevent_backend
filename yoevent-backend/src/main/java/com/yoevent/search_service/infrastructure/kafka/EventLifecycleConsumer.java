package com.yoevent.search_service.infrastructure.kafka;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.yoevent.search_service.domain.model.EventSearchResult;
import com.yoevent.search_service.domain.port.out.EventIndexPort;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.annotation.Profile;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

/**
 * Search index Kafka consumer — disabled by default in the monolith.
 * Activate with Spring profile "kafka" if Kafka + Elasticsearch are available.
 *
 * TODO: Replace @KafkaListener with @EventListener once a suitable
 *       event-lifecycle domain event is published in-process.
 */
@Component
@Profile("kafka")
@RequiredArgsConstructor
@Slf4j
public class EventLifecycleConsumer {

    private final EventIndexPort eventIndexPort;
    private final ObjectMapper objectMapper;

    @KafkaListener(topics = "event-lifecycle", groupId = "search-service-group")
    public void consume(String message) {
        log.info("Received Kafka message: {}", message);
        try {
            JsonNode node = objectMapper.readTree(message);
            String action = node.get("action").asText();
            String eventId = node.get("eventId").asText();

            if ("DELETE".equalsIgnoreCase(action)) {
                eventIndexPort.removeById(eventId)
                        .doOnSuccess(v -> log.info("Deleted event {} from index", eventId))
                        .doOnError(e -> log.error("Failed to delete event {} from index", eventId, e))
                        .subscribe();
            } else {
                EventSearchResult result = EventSearchResult.builder()
                        .id(eventId)
                        .tenantId(node.has("tenantId") ? node.get("tenantId").asText() : null)
                        .title(node.has("title") ? node.get("title").asText() : null)
                        .description(node.has("description") ? node.get("description").asText() : null)
                        .category(node.has("category") ? node.get("category").asText() : null)
                        .isPaid(node.has("isPaid") ? node.get("isPaid").asBoolean() : null)
                        .build();

                eventIndexPort.index(result)
                        .doOnSuccess(v -> log.info("Indexed event {} in search index", eventId))
                        .doOnError(e -> log.error("Failed to index event {} in search index", eventId, e))
                        .subscribe();
            }
        } catch (Exception e) {
            log.error("Failed to parse Kafka payload: {}", message, e);
        }
    }
}
