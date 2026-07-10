package com.yoevent.payment_service.infrastructure.messaging;

import com.yoevent.events.SubscriptionPaymentSuccessfulEvent;
import com.yoevent.payment_service.domain.port.out.EventPublisherPort;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Component;

/**
 * In the monolith, Kafka is replaced by Spring ApplicationEvents.
 */
@Component("paymentKafkaPublisher")
@RequiredArgsConstructor
@Slf4j
public class KafkaEventPublisherAdapter implements EventPublisherPort {

    private final ApplicationEventPublisher applicationEventPublisher;

    @Override
    public void publishSubscriptionPaymentSuccessful(SubscriptionPaymentSuccessfulEvent event) {
        applicationEventPublisher.publishEvent(event);
        log.info("Published (in-process) subscription-payment-successful event for tenant {}", event.getTenantId());
    }
}
