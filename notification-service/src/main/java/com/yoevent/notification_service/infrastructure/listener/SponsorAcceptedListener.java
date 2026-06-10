package com.yoevent.notification_service.infrastructure.listener;

import com.yoevent.events.EventJsonMapper;
import com.yoevent.events.KafkaTopics;
import com.yoevent.events.SponsorAcceptedEvent;
import com.yoevent.notification_service.domain.port.in.NotificationUseCase;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
@Slf4j
public class SponsorAcceptedListener {

    private final NotificationUseCase notificationUseCase;

    @KafkaListener(topics = KafkaTopics.SPONSOR_ACCEPTED, groupId = "notification-service-group")
    public void handleSponsorAccepted(String payload) {
        log.info("Received sponsor-accepted: {}", payload);
        try {
            SponsorAcceptedEvent event = EventJsonMapper.fromJson(payload, SponsorAcceptedEvent.class);
            notificationUseCase.handleSponsorAccepted(event);
        } catch (Exception e) {
            log.error("Failed to process sponsor-accepted payload: {}", payload, e);
        }
    }
}
