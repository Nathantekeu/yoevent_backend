package com.yoevent.event_service.application.service;

import com.yoevent.common.tenant.TenantGuard;

import com.yoevent.event_service.domain.port.in.FeedbackUseCase;
import com.yoevent.event_service.domain.port.out.FeedbackRepositoryPort;
import com.yoevent.event_service.domain.port.out.EventRepositoryPort;
import com.yoevent.event_service.domain.port.out.TicketingServicePort;
import com.yoevent.event_service.infrastructure.exception.BadRequestException;
import com.yoevent.event_service.infrastructure.exception.ResourceNotFoundException;
import com.yoevent.event_service.infrastructure.persistence.mapper.FeedbackEntityMapper;
import com.yoevent.event_service.infrastructure.web.dto.FeedbackRequest;
import com.yoevent.event_service.infrastructure.web.dto.FeedbackResponse;
import com.yoevent.event_service.infrastructure.web.mapper.FeedbackMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class FeedbackService implements FeedbackUseCase {

    private final FeedbackRepositoryPort repository;
    private final EventRepositoryPort eventRepository;
    private final TicketingServicePort ticketingServicePort;

    @Override
    public List<FeedbackResponse> findAll() {
        return repository.findAll().stream()
                .map(d -> FeedbackMapper.toDto(FeedbackEntityMapper.toEntity(d)))
                .collect(Collectors.toList());
    }

    @Override
    public Page<FeedbackResponse> findAll(Pageable pageable) {
        return com.yoevent.event_service.application.util.PageUtil.paginate(findAll(), pageable);
    }

    @Override
    public FeedbackResponse findById(UUID id) {
        return repository.findById(id)
                .map(d -> FeedbackMapper.toDto(FeedbackEntityMapper.toEntity(d)))
                .orElseThrow(() -> new ResourceNotFoundException("Feedback not found with id: " + id));
    }

    @Override
    public FeedbackResponse save(FeedbackRequest request) {
        UUID userId = request.getUserId();
        if (userId == null) {
            String ctxUserId = com.yoevent.common.tenant.TenantContext.getUserId();
            if (ctxUserId != null && !ctxUserId.isBlank()) {
                userId = UUID.fromString(ctxUserId);
            }
        }
        if (userId == null) {
            throw new BadRequestException("User must be logged in to submit feedback.");
        }

        var event = eventRepository.findById(request.getEventId())
                .orElseThrow(() -> new ResourceNotFoundException("Event not found with id: " + request.getEventId()));

        boolean isRegistered = ticketingServicePort.isUserRegistered(userId, request.getEventId());
        if (!isRegistered) {
            throw new BadRequestException("Only registered attendees who bought a ticket can submit feedback for this event.");
        }

        var domain = FeedbackEntityMapper.toDomain(FeedbackMapper.toEntity(request));
        domain.setUserId(userId);
        domain.setTenantId(event.getTenantId());
        var saved = repository.save(domain);
        return FeedbackMapper.toDto(FeedbackEntityMapper.toEntity(saved));
    }

    @Override
    public FeedbackResponse update(UUID id, FeedbackRequest request) {
        var existing = repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Feedback not found with id: " + id));
        TenantGuard.requireTenantAccess(existing.getTenantId());
        var domain = FeedbackEntityMapper.toDomain(FeedbackMapper.toEntity(request));
        domain.setFeedbackId(id);
        domain.setTenantId(existing.getTenantId());
        return FeedbackMapper.toDto(FeedbackEntityMapper.toEntity(repository.save(domain)));
    }

    @Override
    public void deleteById(UUID id) {
        var existing = repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Feedback not found with id: " + id));
        TenantGuard.requireTenantAccess(existing.getTenantId());
        repository.deleteById(id);
    }
}
