package com.yoevent.ticketing_service.infrastructure.client;

import com.yoevent.ticketing_service.domain.port.out.EventServicePort;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;

import java.time.LocalDateTime;
import java.time.OffsetDateTime;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

@Component
@RequiredArgsConstructor
@Slf4j
public class RestTemplateEventServiceAdapter implements EventServicePort {

    private final RestTemplate restTemplate;

    @Value("${services.event.url}")
    private String eventServiceUrl;

    @Override
    public Optional<LocalDateTime> getEventEndDate(UUID eventId) {
        try {
            @SuppressWarnings("unchecked")
            Map<String, Object> event = restTemplate.getForObject(
                    eventServiceUrl + "/api/v1/events/" + eventId, Map.class);
            if (event == null || event.get("endDate") == null) {
                return Optional.empty();
            }
            return Optional.of(parseDateTime(event.get("endDate").toString()));
        } catch (Exception e) {
            log.error("Failed to fetch event {} end date: {}", eventId, e.getMessage());
            return Optional.empty();
        }
    }

    @Override
    public Optional<Boolean> isApprovalRequired(UUID eventId) {
        try {
            @SuppressWarnings("unchecked")
            Map<String, Object> settings = restTemplate.getForObject(
                    eventServiceUrl + "/api/v1/eventsettingss/event/" + eventId, Map.class);
            if (settings == null || settings.get("requireApproval") == null) {
                return Optional.empty();
            }
            return Optional.of(Boolean.parseBoolean(settings.get("requireApproval").toString()));
        } catch (Exception e) {
            log.warn("Failed to fetch event settings for approval check on event {}: {}", eventId, e.getMessage());
            return Optional.empty();
        }
    }

    private LocalDateTime parseDateTime(String str) {
        try {
            return LocalDateTime.parse(str);
        } catch (Exception e) {
            return OffsetDateTime.parse(str).toLocalDateTime();
        }
    }
}
