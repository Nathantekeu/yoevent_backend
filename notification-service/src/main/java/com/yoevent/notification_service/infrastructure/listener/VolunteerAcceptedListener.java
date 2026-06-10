package com.yoevent.notification_service.infrastructure.listener;

import com.yoevent.events.EventJsonMapper;
import com.yoevent.events.KafkaTopics;
import com.yoevent.events.VolunteerAcceptedEvent;
import com.yoevent.notification_service.domain.port.in.NotificationUseCase;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
@Slf4j
public class VolunteerAcceptedListener {

    private final NotificationUseCase notificationUseCase;

    @KafkaListener(topics = KafkaTopics.VOLUNTEER_ACCEPTED, groupId = "notification-service-group")
    public void handleVolunteerAccepted(String payload) {
        log.info("Received volunteer-accepted: {}", payload);
        try {
            VolunteerAcceptedEvent event = EventJsonMapper.fromJson(payload, VolunteerAcceptedEvent.class);
            notificationUseCase.handleVolunteerAccepted(event);
        } catch (Exception e) {
            log.error("Failed to process volunteer-accepted payload: {}", payload, e);
        }
    }
}
