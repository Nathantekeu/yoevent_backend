package com.yoevent.event_service.application.service;

import com.yoevent.event_service.infrastructure.web.dto.EventRequest;
import com.yoevent.event_service.infrastructure.web.dto.EventResponse;
import com.yoevent.event_service.infrastructure.persistence.entity.Event;
import com.yoevent.event_service.infrastructure.exception.ResourceNotFoundException;
import com.yoevent.event_service.infrastructure.exception.UnauthorizedException;
import com.yoevent.event_service.infrastructure.web.mapper.EventMapper;
import com.yoevent.event_service.infrastructure.persistence.repository.EventRepository;
import com.yoevent.event_service.infrastructure.config.TenantContext;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

/**
 * Service managing events lifecycle, publishing changes to Kafka for Search indexing.
 *
 * @author Thomas Djotio Ndié
 * @since 2026-05-27
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class EventService {

    private final EventRepository repository;
    private final KafkaTemplate<String, Object> kafkaTemplate;

    private static final String TOPIC = "event-lifecycle";

    // Tier limits
    private static final int FREE_MAX_EVENTS = 3;
    private static final int BASIC_MAX_EVENTS = 20;

    public List<EventResponse> findAll() {
        return repository.findAll().stream()
                .map(EventMapper::toDto)
                .collect(Collectors.toList());
    }

    public List<EventResponse> findByTenantId(UUID tenantId) {
        return repository.findByTenantId(tenantId).stream()
                .map(EventMapper::toDto)
                .collect(Collectors.toList());
    }

    public EventResponse findById(UUID id) {
        Event entity = repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Event not found with id: " + id));
        return EventMapper.toDto(entity);
    }

    /**
     * @param plan_tier comes from X-Plan-Tier gateway header (FREE, BASIC, PREMIUM)
     */
    @Transactional
    public EventResponse save(EventRequest request, String plan_tier) {
        assertTenantOwnership(request.getTenantId());
        enforceTierLimits(request, plan_tier);

        Event entity = EventMapper.toEntity(request);
        entity.setCreatedAt(LocalDateTime.now());
        EventResponse response = EventMapper.toDto(repository.save(entity));

        publishLifecycleEvent("CREATE", response);

        return response;
    }

    @Transactional
    public EventResponse update(UUID id, EventRequest request, String plan_tier) {
        repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Event not found with id: " + id));

        assertTenantOwnership(request.getTenantId());

        if (Boolean.TRUE.equals(request.getIsPaid())) {
            requireAtLeastBasic(plan_tier, "Paid events require BASIC or PREMIUM plan");
        }

        Event updated_entity = EventMapper.toEntity(request);
        updated_entity.setEventId(id);
        EventResponse response = EventMapper.toDto(repository.save(updated_entity));

        publishLifecycleEvent("UPDATE", response);

        return response;
    }

    @Transactional
    public EventResponse cancelEvent(UUID id) {
        Event event = repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Event not found with id: " + id));

        assertTenantOwnership(event.getTenantId());

        if ("CANCELLED".equals(event.getStatus())) {
            throw new com.yoevent.event_service.infrastructure.exception.BadRequestException("Event is already cancelled");
        }

        event.setStatus("CANCELLED");
        EventResponse response = EventMapper.toDto(repository.save(event));

        publishCancelledEvent(response);
        publishLifecycleEvent("UPDATE", response);

        return response;
    }

    @Transactional
    public void deleteById(UUID id) {
        Event event = repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Event not found with id: " + id));

        assertTenantOwnership(event.getTenantId());
        repository.deleteById(id);

        publishLifecycleEvent("DELETE", EventMapper.toDto(event));
    }

    private void publishLifecycleEvent(String action, EventResponse event) {
        try {
            log.info("Publishing event-lifecycle event: action={}, id={}", action, event.getEventId());
            // Build a simple payload containing action and event details
            String payload = String.format(
                    "{\"action\":\"%s\", \"eventId\":\"%s\", \"tenantId\":\"%s\", \"title\":\"%s\", \"description\":\"%s\", \"isPaid\":%b}",
                    action,
                    event.getEventId(),
                    event.getTenantId() != null ? event.getTenantId() : "",
                    event.getTitle() != null ? event.getTitle().replace("\"", "\\\"") : "",
                    event.getDescription() != null ? event.getDescription().replace("\"", "\\\"") : "",
                    event.getIsPaid() != null ? event.getIsPaid() : false
            );
            kafkaTemplate.send(TOPIC, event.getEventId().toString(), payload);
        } catch (Exception e) {
            log.error("Failed to publish event lifecycle Kafka event for event ID {}", event.getEventId(), e);
        }
    }

    private void publishCancelledEvent(EventResponse event) {
        try {
            log.info("Publishing event-cancelled for event: {}", event.getEventId());
            String payload = String.format(
                    "{\"eventId\":\"%s\", \"tenantId\":\"%s\", \"isPaid\":%b, \"title\":\"%s\"}",
                    event.getEventId(),
                    event.getTenantId() != null ? event.getTenantId() : "",
                    event.getIsPaid() != null ? event.getIsPaid() : false,
                    event.getTitle() != null ? event.getTitle().replace("\"", "\\\"") : ""
            );
            kafkaTemplate.send("event-cancelled", event.getEventId().toString(), payload);
        } catch (Exception e) {
            log.error("Failed to publish event-cancelled for event ID {}", event.getEventId(), e);
        }
    }

    private void enforceTierLimits(EventRequest request, String plan_tier) {
        String tier = plan_tier != null ? plan_tier.toUpperCase() : "FREE";

        if ("FREE".equals(tier)) {
            if (Boolean.TRUE.equals(request.getIsPaid())) {
                throw new IllegalStateException("FREE plan cannot create paid events. Upgrade to BASIC or PREMIUM.");
            }
            if (request.getTenantId() != null) {
                long current = repository.countByTenantId(request.getTenantId());
                if (current >= FREE_MAX_EVENTS) {
                    throw new IllegalStateException(
                            "FREE plan is limited to " + FREE_MAX_EVENTS + " events. Upgrade to create more.");
                }
            }
        } else if ("BASIC".equals(tier)) {
            if (request.getTenantId() != null) {
                long current = repository.countByTenantId(request.getTenantId());
                if (current >= BASIC_MAX_EVENTS) {
                    throw new IllegalStateException(
                            "BASIC plan is limited to " + BASIC_MAX_EVENTS + " events. Upgrade to PREMIUM.");
                }
            }
        }
        // PREMIUM: no limits
    }

    private void requireAtLeastBasic(String plan_tier, String message) {
        String tier = plan_tier != null ? plan_tier.toUpperCase() : "FREE";
        if ("FREE".equals(tier)) {
            throw new IllegalStateException(message);
        }
    }

    private void assertTenantOwnership(UUID requestedTenantId) {
        String contextTenantId = TenantContext.getTenantId();
        if (contextTenantId == null || contextTenantId.isBlank()) {
            return; // super-admin or internal call — allow
        }
        if (requestedTenantId == null || !contextTenantId.equals(requestedTenantId.toString())) {
            throw new UnauthorizedException("You are not authorized to manage events for this tenant");
        }
    }
}