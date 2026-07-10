package com.yoevent.notification_service.infrastructure.listener;

import com.yoevent.events.RegistrationConfirmedEvent;
import com.yoevent.notification_service.domain.port.in.NotificationUseCase;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
@Slf4j
public class RegistrationConfirmationListener {

    private final NotificationUseCase notificationUseCase;

    @EventListener
    public void handleRegistrationConfirmed(RegistrationConfirmedEvent event) {
        log.info("Received (in-process) registration-confirmed for {}", event.getRegistrationId());
        notificationUseCase.handleRegistrationConfirmed(event);
    }
}
