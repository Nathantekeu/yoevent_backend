package com.yoevent.notification_service.infrastructure.listener;

import com.yoevent.events.EventJsonMapper;
import com.yoevent.events.KafkaTopics;
import com.yoevent.events.RegistrationConfirmedEvent;
import com.yoevent.notification_service.domain.port.in.NotificationUseCase;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
@Slf4j
public class RegistrationConfirmationListener {

    private final NotificationUseCase notificationUseCase;

    @KafkaListener(topics = KafkaTopics.REGISTRATION_CONFIRMED, groupId = "notification-service-group")
    public void handleRegistrationConfirmed(String payload) {
        log.info("Received registration-confirmed: {}", payload);
        try {
            RegistrationConfirmedEvent event = EventJsonMapper.fromJson(payload, RegistrationConfirmedEvent.class);
            notificationUseCase.handleRegistrationConfirmed(event);
        } catch (Exception e) {
            log.error("Failed to process registration-confirmed payload: {}", payload, e);
        }
    }
}
