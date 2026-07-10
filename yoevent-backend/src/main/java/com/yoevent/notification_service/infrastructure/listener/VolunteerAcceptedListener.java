package com.yoevent.notification_service.infrastructure.listener;

import com.yoevent.events.VolunteerAcceptedEvent;
import com.yoevent.notification_service.domain.port.in.NotificationUseCase;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
@Slf4j
public class VolunteerAcceptedListener {

    private final NotificationUseCase notificationUseCase;

    @EventListener
    public void handleVolunteerAccepted(VolunteerAcceptedEvent event) {
        log.info("Received (in-process) volunteer-accepted for connection {}", event.getConnectionId());
        notificationUseCase.handleVolunteerAccepted(event);
    }
}
