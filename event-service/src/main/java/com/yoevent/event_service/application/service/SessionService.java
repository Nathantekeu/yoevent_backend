package com.yoevent.event_service.application.service;

import com.yoevent.event_service.infrastructure.web.dto.SessionRequest;
import com.yoevent.event_service.infrastructure.web.dto.SessionResponse;
import com.yoevent.event_service.infrastructure.persistence.entity.Session;
import com.yoevent.event_service.infrastructure.web.mapper.SessionMapper;
import com.yoevent.event_service.infrastructure.persistence.repository.SessionRepository;
import com.yoevent.event_service.infrastructure.exception.ResourceNotFoundException;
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
        Session saved_entity = repository.save(entity);
        return SessionMapper.toDto(saved_entity);
    }

    public SessionResponse update(UUID id, SessionRequest request) {
        Session existing = repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Session not found with id: " + id));
        
        Session updated_entity = SessionMapper.toEntity(request);
        updated_entity.setSessionId(id);
        // keep old createdAt etc.
        
        return SessionMapper.toDto(repository.save(updated_entity));
    }

    public void deleteById(UUID id) {
        if (!repository.existsById(id)) {
            throw new ResourceNotFoundException("Session not found with id: " + id);
        }
        repository.deleteById(id);
    }
}