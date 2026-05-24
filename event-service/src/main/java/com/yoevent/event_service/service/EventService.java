package com.yoevent.event_service.service;

import com.yoevent.event_service.dto.EventRequest;
import com.yoevent.event_service.dto.EventResponse;
import com.yoevent.event_service.entity.Event;
import com.yoevent.event_service.exception.ResourceNotFoundException;
import com.yoevent.event_service.mapper.EventMapper;
import com.yoevent.event_service.repository.EventRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class EventService {

    private final EventRepository repository;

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
     * @param planTier comes from X-Plan-Tier gateway header (FREE, BASIC, PREMIUM)
     */
    public EventResponse save(EventRequest request, String planTier) {
        enforceTierLimits(request, planTier);

        Event entity = EventMapper.toEntity(request);
        entity.setCreatedAt(LocalDateTime.now());
        return EventMapper.toDto(repository.save(entity));
    }

    public EventResponse update(UUID id, EventRequest request, String planTier) {
        repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Event not found with id: " + id));

        if (Boolean.TRUE.equals(request.getIsPaid())) {
            requireAtLeastBasic(planTier, "Paid events require BASIC or PREMIUM plan");
        }

        Event updatedEntity = EventMapper.toEntity(request);
        updatedEntity.setEventId(id);
        return EventMapper.toDto(repository.save(updatedEntity));
    }

    public void deleteById(UUID id) {
        if (!repository.existsById(id)) {
            throw new ResourceNotFoundException("Event not found with id: " + id);
        }
        repository.deleteById(id);
    }

    private void enforceTierLimits(EventRequest request, String planTier) {
        String tier = planTier != null ? planTier.toUpperCase() : "FREE";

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

    private void requireAtLeastBasic(String planTier, String message) {
        String tier = planTier != null ? planTier.toUpperCase() : "FREE";
        if ("FREE".equals(tier)) {
            throw new IllegalStateException(message);
        }
    }
}
