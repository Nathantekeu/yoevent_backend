package com.yoevent.event_service.infrastructure.client;

import com.yoevent.event_service.domain.port.out.TicketingServicePort;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;

import java.util.UUID;

@Component("eventTicketingServiceAdapter")
@RequiredArgsConstructor
@Slf4j
public class RestTemplateTicketingServiceAdapter implements TicketingServicePort {

    private final RestTemplate restTemplate;

    @Value("${services.ticketing.url:http://localhost:8082}")
    private String ticketingServiceUrl;

    @Override
    public boolean isUserRegistered(UUID userId, UUID eventId) {
        try {
            String url = ticketingServiceUrl + "/api/v1/registrations/verify?userId=" + userId + "&eventId=" + eventId;
            Boolean registered = restTemplate.getForObject(url, Boolean.class);
            return Boolean.TRUE.equals(registered);
        } catch (Exception e) {
            log.error("Failed to verify registration with ticketing-service: {}", e.getMessage());
            return false; // Fail closed if check fails
        }
    }
}
