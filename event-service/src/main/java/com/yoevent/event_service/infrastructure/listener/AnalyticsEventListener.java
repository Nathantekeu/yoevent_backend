package com.yoevent.event_service.infrastructure.listener;

import com.yoevent.event_service.domain.exception.CapacityExceededException;
import com.yoevent.event_service.infrastructure.persistence.entity.Event;
import com.yoevent.event_service.infrastructure.persistence.entity.EventAnalytics;
import com.yoevent.event_service.infrastructure.persistence.repository.EventAnalyticsRepository;
import com.yoevent.event_service.infrastructure.persistence.repository.EventRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;
import java.util.Optional;
import java.util.UUID;
import java.util.regex.Matcher;
import java.util.regex.Pattern;



@Component
@RequiredArgsConstructor
@Slf4j
public class AnalyticsEventListener {

    private final EventAnalyticsRepository event_analytics_repository;
    private final EventRepository eventRepository;

    @KafkaListener(topics = "ticket-purchased", groupId = "event-service-group")
    public void handleTicketPurchasedEvent(String payload) {
        log.info("Received ticket-purchased event: {}", payload);
        
        try {
            // Very basic manual parsing for demonstration. 
            // In a real app, Jackson ObjectMapper would deserialize to a DTO.
            Pattern event_id_pattern = Pattern.compile("\"eventId\":\"([^\"]+)\"");
            Matcher matcher = event_id_pattern.matcher(payload);
            
            if (matcher.find()) {
                UUID eventId = UUID.fromString(matcher.group(1));
                
                // Find existing analytics or create new
                EventAnalytics analytics = event_analytics_repository.findAll().stream()
                        .filter(a -> a.getEvent() != null && eventId.equals(a.getEvent().getEventId()))
                        .findFirst()
                        .orElseGet(() -> {
                            com.yoevent.event_service.infrastructure.persistence.entity.Event event_ref = new com.yoevent.event_service.infrastructure.persistence.entity.Event();
                            event_ref.setEventId(eventId);
                            
                            EventAnalytics new_analytics = new EventAnalytics();
                            new_analytics.setEvent(event_ref);
                            new_analytics.setTotalRegistrations(0);
                            return new_analytics;
                        });
                
                // Enforce capacity: current registered count must stay below maxCapacity.
                int currentRegistrations = analytics.getRegisteredCount() != null
                        ? analytics.getRegisteredCount()
                        : (analytics.getTotalRegistrations() != null ? analytics.getTotalRegistrations() : 0);
                Optional<Event> eventOpt = eventRepository.findById(eventId);
                if (eventOpt.isPresent() && eventOpt.get().getMaxCapacity() != null) {
                    int maxCapacity = eventOpt.get().getMaxCapacity();
                    if (currentRegistrations >= maxCapacity) {
                        throw new CapacityExceededException(
                                "Event " + eventId + " has reached its maximum capacity of " + maxCapacity);
                    }
                }

                // Increment registration counts
                analytics.setTotalRegistrations(
                        (analytics.getTotalRegistrations() != null ? analytics.getTotalRegistrations() : 0) + 1);
                analytics.setRegisteredCount(currentRegistrations + 1);
                event_analytics_repository.save(analytics);

                log.info("Updated EventAnalytics for eventId: {}", eventId);
            }
        } catch (Exception e) {
            log.error("Failed to process ticket-purchased event", e);
        }
    }
}