package com.yoevent.ticketing_service.domain.port.out;

import com.yoevent.events.AttendeeNotificationEvent;
import com.yoevent.events.RegistrationConfirmedEvent;
import com.yoevent.events.TicketPurchasedEvent;

public interface EventPublisherPort {

    void publishTicketPurchased(TicketPurchasedEvent event);

    void publishRegistrationConfirmed(RegistrationConfirmedEvent event);

    void publishAttendeeNotification(AttendeeNotificationEvent event);
}
