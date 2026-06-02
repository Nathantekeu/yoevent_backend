package com.yoevent.event_service.application.service;

import com.yoevent.event_service.infrastructure.web.dto.FeedbackRequest;
import com.yoevent.event_service.infrastructure.web.dto.FeedbackResponse;
import com.yoevent.event_service.infrastructure.persistence.entity.Feedback;
import com.yoevent.event_service.infrastructure.web.mapper.FeedbackMapper;
import com.yoevent.event_service.infrastructure.persistence.repository.FeedbackRepository;
import com.yoevent.event_service.infrastructure.exception.ResourceNotFoundException;
import org.springframework.stereotype.Service;
import lombok.RequiredArgsConstructor;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;



@Service
@RequiredArgsConstructor
public class FeedbackService {

    private final FeedbackRepository repository;

    public List<FeedbackResponse> findAll() {
        return repository.findAll().stream()
                .map(FeedbackMapper::toDto)
                .collect(Collectors.toList());
    }

    public FeedbackResponse findById(UUID id) {
        Feedback entity = repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Feedback not found with id: " + id));
        return FeedbackMapper.toDto(entity);
    }

    public FeedbackResponse save(FeedbackRequest request) {
        Feedback entity = FeedbackMapper.toEntity(request);
        Feedback saved_entity = repository.save(entity);
        return FeedbackMapper.toDto(saved_entity);
    }

    public FeedbackResponse update(UUID id, FeedbackRequest request) {
        Feedback existing = repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Feedback not found with id: " + id));
        
        Feedback updated_entity = FeedbackMapper.toEntity(request);
        updated_entity.setFeedbackId(id);
        // keep old createdAt etc.
        
        return FeedbackMapper.toDto(repository.save(updated_entity));
    }

    public void deleteById(UUID id) {
        if (!repository.existsById(id)) {
            throw new ResourceNotFoundException("Feedback not found with id: " + id);
        }
        repository.deleteById(id);
    }
}