package com.yoevent.event_service.service;

import com.yoevent.event_service.dto.SessionSpeakerRequest;
import com.yoevent.event_service.dto.SessionSpeakerResponse;
import com.yoevent.event_service.entity.SessionSpeaker;
import com.yoevent.event_service.mapper.SessionSpeakerMapper;
import com.yoevent.event_service.repository.SessionSpeakerRepository;
import com.yoevent.event_service.exception.ResourceNotFoundException;
import org.springframework.stereotype.Service;
import lombok.RequiredArgsConstructor;

import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class SessionSpeakerService {

    private final SessionSpeakerRepository repository;

    public List<SessionSpeakerResponse> findAll() {
        return repository.findAll().stream()
                .map(SessionSpeakerMapper::toDto)
                .collect(Collectors.toList());
    }

    public SessionSpeakerResponse findById(UUID id) {
        SessionSpeaker entity = repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("SessionSpeaker not found with id: " + id));
        return SessionSpeakerMapper.toDto(entity);
    }

    public SessionSpeakerResponse save(SessionSpeakerRequest request) {
        SessionSpeaker entity = SessionSpeakerMapper.toEntity(request);
        SessionSpeaker savedEntity = repository.save(entity);
        return SessionSpeakerMapper.toDto(savedEntity);
    }

    public SessionSpeakerResponse update(UUID id, SessionSpeakerRequest request) {
        SessionSpeaker existing = repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("SessionSpeaker not found with id: " + id));
        
        SessionSpeaker updatedEntity = SessionSpeakerMapper.toEntity(request);
        updatedEntity.setId(id);
        // keep old created_at etc.
        
        return SessionSpeakerMapper.toDto(repository.save(updatedEntity));
    }

    public void deleteById(UUID id) {
        if (!repository.existsById(id)) {
            throw new ResourceNotFoundException("SessionSpeaker not found with id: " + id);
        }
        repository.deleteById(id);
    }
}
