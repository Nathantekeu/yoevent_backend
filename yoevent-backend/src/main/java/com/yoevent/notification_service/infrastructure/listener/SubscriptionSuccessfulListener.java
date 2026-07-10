package com.yoevent.notification_service.infrastructure.listener;

import com.yoevent.events.SubscriptionPaymentSuccessfulEvent;
import com.yoevent.notification_service.domain.port.in.NotificationUseCase;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
@Slf4j
public class SubscriptionSuccessfulListener {

    private final NotificationUseCase notificationUseCase;

    @EventListener
    public void handleSubscriptionSuccessful(SubscriptionPaymentSuccessfulEvent event) {
        log.info("Received (in-process) subscription-payment-successful for tenant {}", event.getTenantId());
        notificationUseCase.handleSubscriptionPaymentSuccessful(event);
    }
}
