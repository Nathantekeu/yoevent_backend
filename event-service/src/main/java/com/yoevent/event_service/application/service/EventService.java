package com.yoevent.event_service.application.service;

import com.yoevent.common.tenant.TenantGuard;
import com.yoevent.event_service.domain.model.Event;
import com.yoevent.event_service.domain.model.EventSchedule;
import com.yoevent.event_service.domain.port.in.CloudinaryUseCase;
import com.yoevent.event_service.domain.port.in.EventUseCase;
import com.yoevent.event_service.domain.port.out.AuthServicePort;
import com.yoevent.event_service.domain.port.out.EventRepositoryPort;
import com.yoevent.event_service.domain.port.out.EventScheduleRepositoryPort;
import com.yoevent.event_service.domain.port.out.EventSectionRepositoryPort;
import com.yoevent.event_service.domain.port.out.OutboxRepositoryPort;
import com.yoevent.event_service.application.exception.BadRequestException;
import com.yoevent.event_service.application.exception.ResourceNotFoundException;
import com.yoevent.event_service.infrastructure.persistence.mapper.EventEntityMapper;
import com.yoevent.event_service.infrastructure.persistence.mapper.EventSectionEntityMapper;
import com.yoevent.event_service.application.dto.EventRequest;
import com.yoevent.event_service.application.dto.EventResponse;
import com.yoevent.event_service.infrastructure.web.mapper.EventMapper;
import com.yoevent.event_service.infrastructure.web.mapper.EventSectionMapper;
import com.yoevent.events.EventCancelledEvent;
import com.yoevent.events.EventJsonMapper;
import com.yoevent.events.EventLifecycleEvent;
import com.yoevent.events.KafkaTopics;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.io.InputStream;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class EventService implements EventUseCase {

    private final EventRepositoryPort repository;
    private final EventScheduleRepositoryPort eventScheduleRepository;
    private final EventSectionRepositoryPort eventSectionRepository;
    private final CloudinaryUseCase cloudinaryUseCase;
    private final OutboxRepositoryPort outboxRepositoryPort;
    private final AuthServicePort authServicePort;

    @Override
    public List<EventResponse> findAll() {
        return repository.findAll().stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    @Override
    public List<EventResponse> findByTenantId(UUID tenantId) {
        return repository.findByTenantId(tenantId).stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    @Override
    public EventResponse findById(UUID id) {
        Event event = repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Event not found with id: " + id));
        return mapToResponse(event);
    }

    @Override
    @Transactional
    public EventResponse save(EventRequest request, String planTier) {
        assertTenantOwnership(request.getTenantId());
        enforceTierLimits(request, planTier);

        Event domain = EventEntityMapper.toDomain(EventMapper.toEntity(request));
        if (domain.getStatus() == null || domain.getStatus().isBlank()) {
            domain.setStatus("DRAFT");
        }
        if ("PUBLISHED".equalsIgnoreCase(domain.getStatus()) && domain.getPublishedAt() == null) {
            domain.setPublishedAt(LocalDateTime.now());
        }
        domain.setCreatedAt(LocalDateTime.now());
        EventResponse response = mapToResponse(repository.save(domain));

        publishLifecycleEvent("CREATE", response);
        return response;
    }

    @Override
    @Transactional
    public EventResponse update(UUID id, EventRequest request, String planTier) {
        Event existing = repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Event not found with id: " + id));

        assertTenantOwnership(request.getTenantId());

        if (Boolean.TRUE.equals(request.getIsPaid())) {
            requireAtLeastBasic(planTier, "Paid events require BASIC or PREMIUM plan");
        }

        Event domain = EventEntityMapper.toDomain(EventMapper.toEntity(request));
        domain.setEventId(id);
        domain.setCreatedAt(existing.getCreatedAt());
        domain.setPublishedAt(existing.getPublishedAt());
        if ("PUBLISHED".equalsIgnoreCase(domain.getStatus()) && domain.getPublishedAt() == null) {
            domain.setPublishedAt(LocalDateTime.now());
        }
        domain.setUpdatedAt(LocalDateTime.now());
        EventResponse response = mapToResponse(repository.save(domain));

        publishLifecycleEvent("UPDATE", response);
        return response;
    }

    @Override
    @Transactional
    public EventResponse publishEvent(UUID id) {
        Event event = repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Event not found with id: " + id));

        assertTenantOwnership(event.getTenantId());

        if ("CANCELLED".equalsIgnoreCase(event.getStatus())) {
            throw new BadRequestException("Cancelled event cannot be published");
        }
        if ("PUBLISHED".equalsIgnoreCase(event.getStatus())) {
            throw new BadRequestException("Event is already published");
        }

        event.setStatus("PUBLISHED");
        if (event.getPublishedAt() == null) {
            event.setPublishedAt(LocalDateTime.now());
        }
        event.setUpdatedAt(LocalDateTime.now());

        EventResponse response = mapToResponse(repository.save(event));
        publishLifecycleEvent("PUBLISH", response);
        return response;
    }

    @Override
    @Transactional
    public EventResponse cancelEvent(UUID id) {
        Event event = repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Event not found with id: " + id));

        assertTenantOwnership(event.getTenantId());

        if ("CANCELLED".equals(event.getStatus())) {
            throw new BadRequestException("Event is already cancelled");
        }

        event.setStatus("CANCELLED");
        EventResponse response = mapToResponse(repository.save(event));

        publishCancelledEvent(response);
        publishLifecycleEvent("UPDATE", response);
        return response;
    }

    @Override
    @Transactional
    public EventResponse cloneEvent(UUID id) {
        Event source = repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Event not found with id: " + id));

        assertTenantOwnership(source.getTenantId());

        Event clone = new Event();
        clone.setTenantId(source.getTenantId());
        clone.setOrganizerId(source.getOrganizerId());
        clone.setTitle(source.getTitle() + " (Copy)");
        clone.setDescription(source.getDescription());
        clone.setStatus("DRAFT");
        clone.setFormat(source.getFormat());
        clone.setVisibility(source.getVisibility());
        clone.setIsPaid(source.getIsPaid());
        clone.setMaxCapacity(source.getMaxCapacity());
        clone.setCurrency(source.getCurrency());
        clone.setEventCategory(source.getEventCategory());
        clone.setCoverImage(source.getCoverImage());
        clone.setCreatedAt(LocalDateTime.now());

        EventResponse response = mapToResponse(repository.save(clone));
        publishLifecycleEvent("CREATE", response);
        return response;
    }

    @Override
    @Transactional
    public void deleteById(UUID id) {
        Event event = repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Event not found with id: " + id));

        assertTenantOwnership(event.getTenantId());
        repository.deleteById(id);

        publishLifecycleEvent("DELETE", mapToResponse(event));
    }

    @Override
    @Transactional
    public String uploadCoverImage(UUID id, InputStream inputStream, String originalFilename) {
        Event event = repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Event not found: " + id));

        assertTenantOwnership(event.getTenantId());

        String url = cloudinaryUseCase.upload(inputStream, originalFilename, "events/covers");
        event.setCoverImage(url);
        repository.save(event);
        return url;
    }

    @Override
    @Transactional
    public String uploadImage(InputStream inputStream, String originalFilename) {
        return cloudinaryUseCase.upload(inputStream, originalFilename, "general");
    }

    private EventResponse mapToResponse(Event event) {
        if (event == null) {
            return null;
        }
        EventResponse response = EventMapper.toDto(EventEntityMapper.toEntity(event));
        response.setUpdatedAt(event.getUpdatedAt());
        response.setPublishedAt(event.getPublishedAt());
        if (event.getEventId() != null) {
            List<EventSchedule> schedules = eventScheduleRepository.findByEventId(event.getEventId());
            if (schedules != null && !schedules.isEmpty()) {
                LocalDateTime minStart = null;
                LocalDateTime maxEnd = null;
                for (EventSchedule schedule : schedules) {
                    if (schedule.getStartDatetime() != null
                            && (minStart == null || schedule.getStartDatetime().isBefore(minStart))) {
                        minStart = schedule.getStartDatetime();
                    }
                    if (schedule.getEndDatetime() != null
                            && (maxEnd == null || schedule.getEndDatetime().isAfter(maxEnd))) {
                        maxEnd = schedule.getEndDatetime();
                    }
                }
                response.setStartDate(minStart);
                response.setEndDate(maxEnd);
            }
            response.setSections(eventSectionRepository.findByEventId(event.getEventId()).stream()
                    .map(section -> EventSectionMapper.toDto(EventSectionEntityMapper.toEntity(section)))
                    .collect(Collectors.toList()));
        }
        return response;
    }

    private void publishLifecycleEvent(String action, EventResponse event) {
        try {
            log.info("Publishing event-lifecycle event: action={}, id={}", action, event.getEventId());
            EventLifecycleEvent payload = EventLifecycleEvent.builder()
                    .action(action)
                    .eventId(event.getEventId().toString())
                    .tenantId(event.getTenantId() != null ? event.getTenantId().toString() : null)
                    .title(event.getTitle())
                    .description(event.getDescription())
                    .isPaid(event.getIsPaid())
                    .build();
            enqueueOutbox(KafkaTopics.EVENT_LIFECYCLE, event.getEventId().toString(), EventJsonMapper.toJson(payload));
        } catch (Exception e) {
            log.error("Failed to publish event lifecycle Kafka event for event ID {}", event.getEventId(), e);
        }
    }

    private void publishCancelledEvent(EventResponse event) {
        try {
            log.info("Publishing event-cancelled for event: {}", event.getEventId());
            EventCancelledEvent payload = EventCancelledEvent.builder()
                    .eventId(event.getEventId().toString())
                    .tenantId(event.getTenantId() != null ? event.getTenantId().toString() : null)
                    .isPaid(event.getIsPaid())
                    .title(event.getTitle())
                    .build();
            enqueueOutbox(KafkaTopics.EVENT_CANCELLED, event.getEventId().toString(), EventJsonMapper.toJson(payload));
        } catch (Exception e) {
            log.error("Failed to publish event-cancelled for event ID {}", event.getEventId(), e);
        }
    }

    private void enforceTierLimits(EventRequest request, String planTier) {
        String tier = planTier != null ? planTier.toUpperCase() : "FREE";

        if ("FREE".equals(tier) && Boolean.TRUE.equals(request.getIsPaid())) {
            throw new IllegalStateException("FREE plan cannot create paid events. Upgrade to BASIC or PREMIUM.");
        }
        if (request.getTenantId() != null) {
            AuthServicePort.TenantLimits limits = authServicePort.getTenantLimits(request.getTenantId());
            if (limits.maxEvents() != null) {
                long current = repository.countByTenantId(request.getTenantId());
                if (current >= limits.maxEvents()) {
                    throw new IllegalStateException(
                            limits.planName() + " plan is limited to " + limits.maxEvents()
                                    + " events. Upgrade to create more.");
                }
            }
        }
    }

    private void requireAtLeastBasic(String planTier, String message) {
        String tier = planTier != null ? planTier.toUpperCase() : "FREE";
        if ("FREE".equals(tier)) {
            throw new IllegalStateException(message);
        }
    }

    private void assertTenantOwnership(UUID requestedTenantId) {
        TenantGuard.requireTenantAccess(requestedTenantId);
    }

    private void enqueueOutbox(String topic, String key, String payload) {
        outboxRepositoryPort.enqueueEvent(topic, key, payload);
    }
}
