package com.yoevent.notification_service.infrastructure.listener;

import com.yoevent.events.SponsorAcceptedEvent;
import com.yoevent.notification_service.domain.port.in.NotificationUseCase;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
@Slf4j
public class SponsorAcceptedListener {

    private final NotificationUseCase notificationUseCase;

    @EventListener
    public void handleSponsorAccepted(SponsorAcceptedEvent event) {
        log.info("Received (in-process) sponsor-accepted for sponsor {}", event.getSponsorId());
        notificationUseCase.handleSponsorAccepted(event);
    }
}
