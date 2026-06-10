package com.yoevent.ticketing_service.infrastructure.messaging;

import com.yoevent.events.AttendeeNotificationEvent;
import com.yoevent.events.EventJsonMapper;
import com.yoevent.events.KafkaTopics;
import com.yoevent.events.RegistrationConfirmedEvent;
import com.yoevent.events.TicketPurchasedEvent;
import com.yoevent.ticketing_service.domain.port.out.EventPublisherPort;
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
    public void publishTicketPurchased(TicketPurchasedEvent event) {
        try {
            String payload = EventJsonMapper.toJson(event);
            kafkaTemplate.send(KafkaTopics.TICKET_PURCHASED, event.getEventId(), payload);
            log.info("Published ticket-purchased event for order {}", event.getOrderId());
        } catch (Exception e) {
            log.error("Failed to publish ticket-purchased event for order {}", event.getOrderId(), e);
        }
    }

    @Override
    public void publishRegistrationConfirmed(RegistrationConfirmedEvent event) {
        try {
            String payload = EventJsonMapper.toJson(event);
            kafkaTemplate.send(KafkaTopics.REGISTRATION_CONFIRMED, event.getRegistrationId(), payload);
            log.info("Published registration-confirmed event for {}", event.getRegistrationId());
        } catch (Exception e) {
            log.warn("Failed to publish registration-confirmed event for {}: {}",
                    event.getRegistrationId(), e.getMessage());
        }
    }

    @Override
    public void publishAttendeeNotification(AttendeeNotificationEvent event) {
        try {
            String payload = EventJsonMapper.toJson(event);
            kafkaTemplate.send(KafkaTopics.ATTENDEE_NOTIFICATION, event.getEventId(), payload);
            log.info("Published attendee-notification for event {}", event.getEventId());
        } catch (Exception e) {
            log.error("Failed to publish attendee-notification for event {}", event.getEventId(), e);
        }
    }
}
