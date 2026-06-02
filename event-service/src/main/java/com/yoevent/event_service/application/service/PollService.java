package com.yoevent.event_service.application.service;

import com.yoevent.event_service.infrastructure.web.dto.PollRequest;
import com.yoevent.event_service.infrastructure.web.dto.PollResponse;
import com.yoevent.event_service.infrastructure.persistence.entity.Poll;
import com.yoevent.event_service.infrastructure.web.mapper.PollMapper;
import com.yoevent.event_service.infrastructure.persistence.repository.PollRepository;
import com.yoevent.event_service.infrastructure.exception.ResourceNotFoundException;
import org.springframework.stereotype.Service;
import lombok.RequiredArgsConstructor;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;



@Service
@RequiredArgsConstructor
public class PollService {

    private final PollRepository repository;

    public List<PollResponse> findAll() {
        return repository.findAll().stream()
                .map(PollMapper::toDto)
                .collect(Collectors.toList());
    }

    public PollResponse findById(UUID id) {
        Poll entity = repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Poll not found with id: " + id));
        return PollMapper.toDto(entity);
    }

    public PollResponse save(PollRequest request) {
        Poll entity = PollMapper.toEntity(request);
        Poll saved_entity = repository.save(entity);
        return PollMapper.toDto(saved_entity);
    }

    public PollResponse update(UUID id, PollRequest request) {
        Poll existing = repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Poll not found with id: " + id));
        
        Poll updated_entity = PollMapper.toEntity(request);
        updated_entity.setPollId(id);
        // keep old createdAt etc.
        
        return PollMapper.toDto(repository.save(updated_entity));
    }

    public void deleteById(UUID id) {
        if (!repository.existsById(id)) {
            throw new ResourceNotFoundException("Poll not found with id: " + id);
        }
        repository.deleteById(id);
    }
}