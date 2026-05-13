package com.yoevent.event_service.service;

import com.yoevent.event_service.dto.SessionRequest;
import com.yoevent.event_service.dto.SessionResponse;
import com.yoevent.event_service.entity.Session;
import com.yoevent.event_service.mapper.SessionMapper;
import com.yoevent.event_service.repository.SessionRepository;
import com.yoevent.event_service.exception.ResourceNotFoundException;
import org.springframework.stereotype.Service;
import lombok.RequiredArgsConstructor;

import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class SessionService {

    private final SessionRepository repository;

    public List<SessionResponse> findAll() {
        return repository.findAll().stream()
                .map(SessionMapper::toDto)
                .collect(Collectors.toList());
    }

    public SessionResponse findById(UUID id) {
        Session entity = repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Session not found with id: " + id));
        return SessionMapper.toDto(entity);
    }

    public SessionResponse save(SessionRequest request) {
        Session entity = SessionMapper.toEntity(request);
        Session savedEntity = repository.save(entity);
        return SessionMapper.toDto(savedEntity);
    }

    public SessionResponse update(UUID id, SessionRequest request) {
        Session existing = repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Session not found with id: " + id));
        
        Session updatedEntity = SessionMapper.toEntity(request);
        updatedEntity.setSessionId(id);
        // keep old created_at etc.
        
        return SessionMapper.toDto(repository.save(updatedEntity));
    }

    public void deleteById(UUID id) {
        if (!repository.existsById(id)) {
            throw new ResourceNotFoundException("Session not found with id: " + id);
        }
        repository.deleteById(id);
    }
}
