package com.yoevent.event_service.service;

import com.yoevent.event_service.dto.PollRequest;
import com.yoevent.event_service.dto.PollResponse;
import com.yoevent.event_service.entity.Poll;
import com.yoevent.event_service.mapper.PollMapper;
import com.yoevent.event_service.repository.PollRepository;
import com.yoevent.event_service.exception.ResourceNotFoundException;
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
        Poll savedEntity = repository.save(entity);
        return PollMapper.toDto(savedEntity);
    }

    public PollResponse update(UUID id, PollRequest request) {
        Poll existing = repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Poll not found with id: " + id));
        
        Poll updatedEntity = PollMapper.toEntity(request);
        updatedEntity.setPollId(id);
        // keep old created_at etc.
        
        return PollMapper.toDto(repository.save(updatedEntity));
    }

    public void deleteById(UUID id) {
        if (!repository.existsById(id)) {
            throw new ResourceNotFoundException("Poll not found with id: " + id);
        }
        repository.deleteById(id);
    }
}
