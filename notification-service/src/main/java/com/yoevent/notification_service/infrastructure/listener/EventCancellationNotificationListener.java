package com.yoevent.notification_service.infrastructure.listener;

import com.yoevent.events.AttendeeNotificationEvent;
import com.yoevent.events.EventJsonMapper;
import com.yoevent.events.KafkaTopics;
import com.yoevent.notification_service.domain.port.in.NotificationUseCase;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
@Slf4j
public class EventCancellationNotificationListener {

    private final NotificationUseCase notificationUseCase;

    @KafkaListener(topics = KafkaTopics.ATTENDEE_NOTIFICATION, groupId = "notification-service-group")
    public void handleAttendeeNotification(String payload) {
        log.info("Received attendee-notification: {}", payload);
        try {
            AttendeeNotificationEvent event = EventJsonMapper.fromJson(payload, AttendeeNotificationEvent.class);
            notificationUseCase.handleAttendeeNotification(event);
        } catch (Exception e) {
            log.error("Failed to process attendee-notification payload: {}", payload, e);
        }
    }
}
