package com.yoevent.event_service.application.service;

import com.yoevent.common.tenant.TenantContext;
import com.yoevent.event_service.application.security.EventAuthorization;
import com.yoevent.event_service.application.validation.EnumValidation;
import com.yoevent.event_service.domain.exception.InvalidStateTransitionException;
import com.yoevent.event_service.domain.model.Event;
import com.yoevent.event_service.domain.model.EventSchedule;
import com.yoevent.event_service.domain.model.EventSection;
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
import org.slf4j.MDC;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.io.InputStream;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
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
        populateMdc();
        return mapBatch(repository.findAll());
    }

    @Override
    public Page<EventResponse> findAll(Pageable pageable) {
        populateMdc();
        Pageable effective = (pageable == null) ? PageRequest.of(0, 20) : pageable;
        Page<Event> page = repository.findAll(effective);
        List<EventResponse> mapped = mapBatch(page.getContent());
        return new org.springframework.data.domain.PageImpl<>(mapped, effective, page.getTotalElements());
    }

    /**
     * Maps a list of events to responses while batch-fetching their schedules and
     * sections by event id, avoiding the per-event N+1 query pattern.
     */
    private List<EventResponse> mapBatch(List<Event> events) {
        if (events == null || events.isEmpty()) {
            return new ArrayList<>();
        }
        List<UUID> ids = events.stream()
                .map(Event::getEventId)
                .filter(java.util.Objects::nonNull)
                .collect(Collectors.toList());

        Map<UUID, List<EventSchedule>> schedulesByEvent = eventScheduleRepository.findByEventIds(ids).stream()
                .filter(s -> s.getEvent() != null && s.getEvent().getEventId() != null)
                .collect(Collectors.groupingBy(s -> s.getEvent().getEventId()));

        Map<UUID, List<EventSection>> sectionsByEvent = eventSectionRepository.findByEventIds(ids).stream()
                .filter(s -> s.getEvent() != null && s.getEvent().getEventId() != null)
                .collect(Collectors.groupingBy(s -> s.getEvent().getEventId()));

        return events.stream()
                .map(event -> mapToResponse(event,
                        schedulesByEvent.getOrDefault(event.getEventId(), Collections.emptyList()),
                        sectionsByEvent.getOrDefault(event.getEventId(), Collections.emptyList())))
                .collect(Collectors.toList());
    }

    @Override
    public List<EventResponse> findByTenantId(UUID tenantId) {
        populateMdc();
        return mapBatch(repository.findByTenantId(tenantId));
    }

    @Override
    public EventResponse findById(UUID id) {
        populateMdc();
        Event event = repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Event not found with id: " + id));
        return mapToResponse(event);
    }

    @Override
    @Transactional
    public EventResponse save(EventRequest request, String planTier) {
        populateMdc();
        EventAuthorization.assertCanManage(request.getTenantId());
        validateEnums(request);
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
        populateMdc();
        Event existing = repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Event not found with id: " + id));

        EventAuthorization.assertCanManage(existing.getTenantId());
        EventAuthorization.assertCanManage(request.getTenantId());
        validateEnums(request);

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
        populateMdc();
        Event event = repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Event not found with id: " + id));

        EventAuthorization.assertCanManage(event.getTenantId());

        if ("CANCELLED".equalsIgnoreCase(event.getStatus())) {
            throw new InvalidStateTransitionException("Cancelled event cannot be published");
        }
        if ("PUBLISHED".equalsIgnoreCase(event.getStatus())) {
            throw new InvalidStateTransitionException("Event is already published");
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
        populateMdc();
        Event event = repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Event not found with id: " + id));

        EventAuthorization.assertCanManage(event.getTenantId());

        if ("CANCELLED".equals(event.getStatus())) {
            throw new InvalidStateTransitionException("Event is already cancelled");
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
        populateMdc();
        Event source = repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Event not found with id: " + id));

        EventAuthorization.assertCanManage(source.getTenantId());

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
        populateMdc();
        Event event = repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Event not found with id: " + id));

        EventAuthorization.assertCanManage(event.getTenantId());
        repository.deleteById(id);

        publishLifecycleEvent("DELETE", mapToResponse(event));
    }

    @Override
    @Transactional
    public String uploadCoverImage(UUID id, InputStream inputStream, String originalFilename) {
        populateMdc();
        Event event = repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Event not found: " + id));

        EventAuthorization.assertCanManage(event.getTenantId());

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
        List<EventSchedule> schedules = event.getEventId() != null
                ? eventScheduleRepository.findByEventId(event.getEventId())
                : Collections.emptyList();
        List<EventSection> sections = event.getEventId() != null
                ? eventSectionRepository.findByEventId(event.getEventId())
                : Collections.emptyList();
        return mapToResponse(event, schedules, sections);
    }

    private EventResponse mapToResponse(Event event, List<EventSchedule> schedules, List<EventSection> sections) {
        if (event == null) {
            return null;
        }
        EventResponse response = EventMapper.toDto(EventEntityMapper.toEntity(event));
        response.setUpdatedAt(event.getUpdatedAt());
        response.setPublishedAt(event.getPublishedAt());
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
        if (sections != null) {
            response.setSections(sections.stream()
                    .map(section -> EventSectionMapper.toDto(EventSectionEntityMapper.toEntity(section)))
                    .collect(Collectors.toList()));
        }
        return response;
    }

    private void publishLifecycleEvent(String action, EventResponse event) {
        log.info("Publishing event-lifecycle event: action={}, id={}", action, event.getEventId());
        EventLifecycleEvent payload = EventLifecycleEvent.builder()
                .action(action)
                .eventId(event.getEventId().toString())
                .tenantId(event.getTenantId() != null ? event.getTenantId().toString() : null)
                .title(event.getTitle())
                .description(event.getDescription())
                .isPaid(event.getIsPaid())
                .build();
        // Write to the transactional outbox. If this fails it must NOT be swallowed:
        // letting it propagate rolls back the surrounding transaction so the event and
        // its outbox record stay consistent (the outbox relay later publishes to Kafka).
        enqueueOutbox(KafkaTopics.EVENT_LIFECYCLE, event.getEventId().toString(), EventJsonMapper.toJson(payload));
    }

    private void publishCancelledEvent(EventResponse event) {
        log.info("Publishing event-cancelled for event: {}", event.getEventId());
        EventCancelledEvent payload = EventCancelledEvent.builder()
                .eventId(event.getEventId().toString())
                .tenantId(event.getTenantId() != null ? event.getTenantId().toString() : null)
                .isPaid(event.getIsPaid())
                .title(event.getTitle())
                .build();
        enqueueOutbox(KafkaTopics.EVENT_CANCELLED, event.getEventId().toString(), EventJsonMapper.toJson(payload));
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

    private void validateEnums(EventRequest request) {
        EnumValidation.validateEventStatus(request.getStatus());
        EnumValidation.validateEventVisibility(request.getVisibility());
        EnumValidation.validateEventFormat(request.getFormat());
    }

    private void populateMdc() {
        MDC.put("tenantId", TenantContext.getTenantId() != null ? TenantContext.getTenantId() : "system");
        MDC.put("userId", TenantContext.getUserId() != null ? TenantContext.getUserId() : "system");
    }

    private void enqueueOutbox(String topic, String key, String payload) {
        outboxRepositoryPort.enqueueEvent(topic, key, payload);
    }
}
