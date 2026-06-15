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
        String payload = EventJsonMapper.toJson(event);
        kafkaTemplate.send(KafkaTopics.TICKET_PURCHASED, event.getEventId(), payload);
        log.info("Published ticket-purchased event for order {}", event.getOrderId());
    }

    @Override
    public void publishRegistrationConfirmed(RegistrationConfirmedEvent event) {
        String payload = EventJsonMapper.toJson(event);
        kafkaTemplate.send(KafkaTopics.REGISTRATION_CONFIRMED, event.getRegistrationId(), payload);
        log.info("Published registration-confirmed event for {}", event.getRegistrationId());
    }

    @Override
    public void publishAttendeeNotification(AttendeeNotificationEvent event) {
        String payload = EventJsonMapper.toJson(event);
        kafkaTemplate.send(KafkaTopics.ATTENDEE_NOTIFICATION, event.getEventId(), payload);
        log.info("Published attendee-notification for event {}", event.getEventId());
    }
}
