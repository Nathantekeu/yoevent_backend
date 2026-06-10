package com.yoevent.notification_service.infrastructure.listener;

import com.yoevent.events.EventJsonMapper;
import com.yoevent.events.KafkaTopics;
import com.yoevent.events.SubscriptionPaymentSuccessfulEvent;
import com.yoevent.notification_service.domain.port.in.NotificationUseCase;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
@Slf4j
public class SubscriptionSuccessfulListener {

    private final NotificationUseCase notificationUseCase;

    @KafkaListener(topics = KafkaTopics.SUBSCRIPTION_PAYMENT_SUCCESSFUL, groupId = "notification-service-group")
    public void handleSubscriptionSuccessful(String payload) {
        log.info("Received subscription-payment-successful: {}", payload);
        try {
            SubscriptionPaymentSuccessfulEvent event =
                    EventJsonMapper.fromJson(payload, SubscriptionPaymentSuccessfulEvent.class);
            notificationUseCase.handleSubscriptionPaymentSuccessful(event);
        } catch (Exception e) {
            log.error("Failed to process subscription-payment-successful payload: {}", payload, e);
        }
    }
}
