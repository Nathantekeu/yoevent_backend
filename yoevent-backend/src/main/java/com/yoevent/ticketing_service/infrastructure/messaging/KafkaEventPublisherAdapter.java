package com.yoevent.ticketing_service.infrastructure.messaging;

import com.yoevent.events.AttendeeNotificationEvent;
import com.yoevent.events.RegistrationConfirmedEvent;
import com.yoevent.events.TicketPurchasedEvent;
import com.yoevent.ticketing_service.domain.port.out.EventPublisherPort;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Component;

/**
 * In the monolith, Kafka is replaced by Spring ApplicationEvents.
 * Events are published in-process and consumed by @EventListener methods
 * in the notification-service and event-service packages.
 */
@Component("ticketingKafkaPublisher")
@RequiredArgsConstructor
@Slf4j
public class KafkaEventPublisherAdapter implements EventPublisherPort {

    private final ApplicationEventPublisher applicationEventPublisher;

    @Override
    public void publishTicketPurchased(TicketPurchasedEvent event) {
        applicationEventPublisher.publishEvent(event);
        log.info("Published (in-process) ticket-purchased event for order {}", event.getOrderId());
    }

    @Override
    public void publishRegistrationConfirmed(RegistrationConfirmedEvent event) {
        applicationEventPublisher.publishEvent(event);
        log.info("Published (in-process) registration-confirmed event for {}", event.getRegistrationId());
    }

    @Override
    public void publishAttendeeNotification(AttendeeNotificationEvent event) {
        applicationEventPublisher.publishEvent(event);
        log.info("Published (in-process) attendee-notification for event {}", event.getEventId());
    }
}
