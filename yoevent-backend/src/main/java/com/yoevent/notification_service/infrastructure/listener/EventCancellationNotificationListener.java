package com.yoevent.notification_service.infrastructure.listener;

import com.yoevent.events.AttendeeNotificationEvent;
import com.yoevent.notification_service.domain.port.in.NotificationUseCase;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
@Slf4j
public class EventCancellationNotificationListener {

    private final NotificationUseCase notificationUseCase;

    @EventListener
    public void handleAttendeeNotification(AttendeeNotificationEvent event) {
        log.info("Received (in-process) attendee-notification for event {}", event.getEventId());
        notificationUseCase.handleAttendeeNotification(event);
    }
}
