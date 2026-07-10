package com.yoevent.notification_service.infrastructure.config;

import lombok.extern.slf4j.Slf4j;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;

/**
 * Kafka DLT/retry consumer config — disabled in the monolith (no Kafka by default).
 * Activate with Spring profile "kafka" if Kafka is available.
 * In the monolith all messaging is handled via Spring ApplicationEvents.
 */
@Configuration
@Profile("kafka")
@Slf4j
public class KafkaConsumerConfig {
    // Kafka listener container factory is not needed when using @EventListener.
    // If Kafka is reintroduced, restore the ConcurrentKafkaListenerContainerFactory bean here.
}
