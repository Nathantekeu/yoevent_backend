package com.yoevent.notification_service.domain.port.in;

import com.yoevent.events.AttendeeNotificationEvent;
import com.yoevent.events.RegistrationConfirmedEvent;
import com.yoevent.events.SponsorAcceptedEvent;
import com.yoevent.events.SubscriptionPaymentSuccessfulEvent;
import com.yoevent.events.VolunteerAcceptedEvent;
import com.yoevent.notification_service.infrastructure.web.dto.NotificationRequest;
import com.yoevent.notification_service.infrastructure.web.dto.NotificationResponse;

import java.util.List;
import java.util.UUID;

public interface NotificationUseCase {

    List<NotificationResponse> findAll();
    NotificationResponse findById(UUID id);
    NotificationResponse save(NotificationRequest request);
    NotificationResponse update(UUID id, NotificationRequest request);
    void deleteById(UUID id);

    void handleSubscriptionPaymentSuccessful(SubscriptionPaymentSuccessfulEvent event);
    void handleAttendeeNotification(AttendeeNotificationEvent event);
    void handleRegistrationConfirmed(RegistrationConfirmedEvent event);
    void handleVolunteerAccepted(VolunteerAcceptedEvent event);
    void handleSponsorAccepted(SponsorAcceptedEvent event);
}
