package com.yoevent.event_service.application.service;

import com.yoevent.event_service.domain.port.in.FeedbackUseCase;
import com.yoevent.event_service.domain.port.out.FeedbackRepositoryPort;
import com.yoevent.event_service.infrastructure.exception.ResourceNotFoundException;
import com.yoevent.event_service.infrastructure.persistence.mapper.FeedbackEntityMapper;
import com.yoevent.event_service.infrastructure.web.dto.FeedbackRequest;
import com.yoevent.event_service.infrastructure.web.dto.FeedbackResponse;
import com.yoevent.event_service.infrastructure.web.mapper.FeedbackMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class FeedbackService implements FeedbackUseCase {

    private final FeedbackRepositoryPort repository;

    @Override
    public List<FeedbackResponse> findAll() {
        return repository.findAll().stream()
                .map(d -> FeedbackMapper.toDto(FeedbackEntityMapper.toEntity(d)))
                .collect(Collectors.toList());
    }

    @Override
    public FeedbackResponse findById(UUID id) {
        return repository.findById(id)
                .map(d -> FeedbackMapper.toDto(FeedbackEntityMapper.toEntity(d)))
                .orElseThrow(() -> new ResourceNotFoundException("Feedback not found with id: " + id));
    }

    @Override
    public FeedbackResponse save(FeedbackRequest request) {
        var domain = FeedbackEntityMapper.toDomain(FeedbackMapper.toEntity(request));
        var saved = repository.save(domain);
        return FeedbackMapper.toDto(FeedbackEntityMapper.toEntity(saved));
    }

    @Override
    public FeedbackResponse update(UUID id, FeedbackRequest request) {
        repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Feedback not found with id: " + id));
        var domain = FeedbackEntityMapper.toDomain(FeedbackMapper.toEntity(request));
        domain.setFeedbackId(id);
        return FeedbackMapper.toDto(FeedbackEntityMapper.toEntity(repository.save(domain)));
    }

    @Override
    public void deleteById(UUID id) {
        if (!repository.existsById(id)) {
            throw new ResourceNotFoundException("Feedback not found with id: " + id);
        }
        repository.deleteById(id);
    }
}
