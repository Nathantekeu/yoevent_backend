package com.yoevent.payment_service.infrastructure.messaging;

import com.yoevent.events.EventJsonMapper;
import com.yoevent.events.KafkaTopics;
import com.yoevent.events.SubscriptionPaymentSuccessfulEvent;
import com.yoevent.payment_service.domain.port.out.EventPublisherPort;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
@Slf4j
public class KafkaEventPublisherAdapter implements EventPublisherPort {

    private final KafkaTemplate<String, String> kafkaTemplate;

    @Override
    public void publishSubscriptionPaymentSuccessful(SubscriptionPaymentSuccessfulEvent event) {
        try {
            String payload = EventJsonMapper.toJson(event);
            kafkaTemplate.send(KafkaTopics.SUBSCRIPTION_PAYMENT_SUCCESSFUL, event.getTenantId(), payload);
            log.info("Published subscription-payment-successful event for tenant {}", event.getTenantId());
        } catch (Exception e) {
            log.error("Failed to publish subscription-payment-successful Kafka event", e);
        }
    }
}
