package com.yoevent.event_service.listener;

import com.yoevent.event_service.entity.EventAnalytics;
import com.yoevent.event_service.repository.EventAnalyticsRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

import java.util.UUID;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

@Component
@RequiredArgsConstructor
@Slf4j
public class AnalyticsEventListener {

    private final EventAnalyticsRepository eventAnalyticsRepository;

    @KafkaListener(topics = "ticket-purchased", groupId = "event-service-group")
    public void handleTicketPurchasedEvent(String payload) {
        log.info("Received ticket-purchased event: {}", payload);
        
        try {
            // Very basic manual parsing for demonstration. 
            // In a real app, Jackson ObjectMapper would deserialize to a DTO.
            Pattern eventIdPattern = Pattern.compile("\"eventId\":\"([^\"]+)\"");
            Matcher matcher = eventIdPattern.matcher(payload);
            
            if (matcher.find()) {
                UUID eventId = UUID.fromString(matcher.group(1));
                
                // Find existing analytics or create new
                EventAnalytics analytics = eventAnalyticsRepository.findAll().stream()
                        .filter(a -> a.getEvent() != null && eventId.equals(a.getEvent().getEventId()))
                        .findFirst()
                        .orElseGet(() -> {
                            com.yoevent.event_service.entity.Event eventRef = new com.yoevent.event_service.entity.Event();
                            eventRef.setEventId(eventId);
                            
                            EventAnalytics newAnalytics = new EventAnalytics();
                            newAnalytics.setEvent(eventRef);
                            newAnalytics.setTotalRegistrations(0);
                            return newAnalytics;
                        });
                
                // Increment registration count
                analytics.setTotalRegistrations(analytics.getTotalRegistrations() + 1);
                eventAnalyticsRepository.save(analytics);
                
                log.info("Updated EventAnalytics for eventId: {}", eventId);
            }
        } catch (Exception e) {
            log.error("Failed to process ticket-purchased event", e);
        }
    }
}
