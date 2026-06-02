package com.yoevent.event_service.application.service;

import com.yoevent.event_service.infrastructure.web.dto.SessionSpeakerRequest;
import com.yoevent.event_service.infrastructure.web.dto.SessionSpeakerResponse;
import com.yoevent.event_service.infrastructure.persistence.entity.SessionSpeaker;
import com.yoevent.event_service.infrastructure.web.mapper.SessionSpeakerMapper;
import com.yoevent.event_service.infrastructure.persistence.repository.SessionSpeakerRepository;
import com.yoevent.event_service.infrastructure.exception.ResourceNotFoundException;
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
        SessionSpeaker saved_entity = repository.save(entity);
        return SessionSpeakerMapper.toDto(saved_entity);
    }

    public SessionSpeakerResponse update(UUID id, SessionSpeakerRequest request) {
        SessionSpeaker existing = repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("SessionSpeaker not found with id: " + id));
        
        SessionSpeaker updated_entity = SessionSpeakerMapper.toEntity(request);
        updated_entity.setId(id);
        // keep old createdAt etc.
        
        return SessionSpeakerMapper.toDto(repository.save(updated_entity));
    }

    public void deleteById(UUID id) {
        if (!repository.existsById(id)) {
            throw new ResourceNotFoundException("SessionSpeaker not found with id: " + id);
        }
        repository.deleteById(id);
    }
}