package com.yoevent.event_service.application.service;

import com.yoevent.common.tenant.TenantContext;
import com.yoevent.event_service.domain.model.Feedback;
import com.yoevent.event_service.domain.port.in.FeedbackUseCase;
import com.yoevent.event_service.domain.port.out.FeedbackRepositoryPort;
import com.yoevent.event_service.infrastructure.exception.ResourceNotFoundException;
import com.yoevent.event_service.infrastructure.persistence.entity.EventAnalytics;
import com.yoevent.event_service.infrastructure.persistence.mapper.FeedbackEntityMapper;
import com.yoevent.event_service.infrastructure.persistence.repository.EventAnalyticsRepository;
import com.yoevent.event_service.infrastructure.persistence.repository.FeedbackRepository;
import com.yoevent.event_service.infrastructure.web.dto.FeedbackRequest;
import com.yoevent.event_service.infrastructure.web.dto.FeedbackResponse;
import com.yoevent.event_service.infrastructure.web.mapper.FeedbackMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.slf4j.MDC;
import com.yoevent.event_service.application.util.PageUtil;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class FeedbackService implements FeedbackUseCase {

    private final FeedbackRepositoryPort repository;
    private final FeedbackRepository feedbackJpaRepository;
    private final EventAnalyticsRepository eventAnalyticsRepository;

    @Override
    public List<FeedbackResponse> findAll() {
        populateMdc();
        return repository.findAll().stream()
                .map(d -> FeedbackMapper.toDto(FeedbackEntityMapper.toEntity(d)))
                .collect(Collectors.toList());
    }

    @Override
    public Page<FeedbackResponse> findAll(Pageable pageable) {
        return PageUtil.paginate(findAll(), pageable);
    }

    @Override
    public FeedbackResponse findById(UUID id) {
        return repository.findById(id)
                .map(d -> FeedbackMapper.toDto(FeedbackEntityMapper.toEntity(d)))
                .orElseThrow(() -> new ResourceNotFoundException("Feedback not found with id: " + id));
    }

    @Override
    @Transactional
    public FeedbackResponse save(FeedbackRequest request) {
        populateMdc();
        var domain = FeedbackEntityMapper.toDomain(FeedbackMapper.toEntity(request));
        var saved = repository.save(domain);
        UUID eventId = eventIdOf(saved);
        if (eventId != null && saved.getRating() != null) {
            recalculateAverageRating(eventId);
        }
        return FeedbackMapper.toDto(FeedbackEntityMapper.toEntity(saved));
    }

    @Override
    @Transactional
    public FeedbackResponse update(UUID id, FeedbackRequest request) {
        populateMdc();
        repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Feedback not found with id: " + id));
        var domain = FeedbackEntityMapper.toDomain(FeedbackMapper.toEntity(request));
        domain.setFeedbackId(id);
        var saved = repository.save(domain);
        UUID eventId = eventIdOf(saved);
        if (eventId != null) {
            recalculateAverageRating(eventId);
        }
        return FeedbackMapper.toDto(FeedbackEntityMapper.toEntity(saved));
    }

    @Override
    @Transactional
    public void deleteById(UUID id) {
        populateMdc();
        Feedback existing = repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Feedback not found with id: " + id));
        repository.deleteById(id);
        UUID eventId = eventIdOf(existing);
        if (eventId != null) {
            recalculateAverageRating(eventId);
        }
    }

    /**
     * Recomputes the average rating for an event from the feedback table and stores it
     * on the event's {@link EventAnalytics} row (creating the row if needed).
     */
    @Transactional
    public void recalculateAverageRating(UUID eventId) {
        Double avg = feedbackJpaRepository.averageRatingByEventId(eventId);
        BigDecimal average = avg == null
                ? null
                : BigDecimal.valueOf(avg).setScale(2, RoundingMode.HALF_UP);

        EventAnalytics analytics = eventAnalyticsRepository.findFirstByEvent_EventId(eventId)
                .orElseGet(() -> {
                    com.yoevent.event_service.infrastructure.persistence.entity.Event eventRef =
                            new com.yoevent.event_service.infrastructure.persistence.entity.Event();
                    eventRef.setEventId(eventId);
                    EventAnalytics created = new EventAnalytics();
                    created.setEvent(eventRef);
                    return created;
                });
        analytics.setAverageRating(average);
        eventAnalyticsRepository.save(analytics);
        log.info("Recalculated average rating for event {}: {}", eventId, average);
    }

    private UUID eventIdOf(Feedback feedback) {
        return feedback.getEvent() != null ? feedback.getEvent().getEventId() : null;
    }

    private void populateMdc() {
        MDC.put("tenantId", TenantContext.getTenantId() != null ? TenantContext.getTenantId() : "system");
        MDC.put("userId", TenantContext.getUserId() != null ? TenantContext.getUserId() : "system");
    }
}
