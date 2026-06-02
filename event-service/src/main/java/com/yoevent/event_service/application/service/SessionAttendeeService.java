package com.yoevent.event_service.application.service;

import com.yoevent.event_service.infrastructure.web.dto.SessionAttendeeRequest;
import com.yoevent.event_service.infrastructure.web.dto.SessionAttendeeResponse;
import com.yoevent.event_service.infrastructure.persistence.entity.SessionAttendee;
import com.yoevent.event_service.infrastructure.web.mapper.SessionAttendeeMapper;
import com.yoevent.event_service.infrastructure.persistence.repository.SessionAttendeeRepository;
import com.yoevent.event_service.infrastructure.exception.ResourceNotFoundException;
import org.springframework.stereotype.Service;
import lombok.RequiredArgsConstructor;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;



@Service
@RequiredArgsConstructor
public class SessionAttendeeService {

    private final SessionAttendeeRepository repository;

    public List<SessionAttendeeResponse> findAll() {
        return repository.findAll().stream()
                .map(SessionAttendeeMapper::toDto)
                .collect(Collectors.toList());
    }

    public SessionAttendeeResponse findById(UUID id) {
        SessionAttendee entity = repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("SessionAttendee not found with id: " + id));
        return SessionAttendeeMapper.toDto(entity);
    }

    public SessionAttendeeResponse save(SessionAttendeeRequest request) {
        SessionAttendee entity = SessionAttendeeMapper.toEntity(request);
        SessionAttendee saved_entity = repository.save(entity);
        return SessionAttendeeMapper.toDto(saved_entity);
    }

    public SessionAttendeeResponse update(UUID id, SessionAttendeeRequest request) {
        SessionAttendee existing = repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("SessionAttendee not found with id: " + id));
        
        SessionAttendee updated_entity = SessionAttendeeMapper.toEntity(request);
        updated_entity.setId(id);
        // keep old createdAt etc.
        
        return SessionAttendeeMapper.toDto(repository.save(updated_entity));
    }

    public void deleteById(UUID id) {
        if (!repository.existsById(id)) {
            throw new ResourceNotFoundException("SessionAttendee not found with id: " + id);
        }
        repository.deleteById(id);
    }
}