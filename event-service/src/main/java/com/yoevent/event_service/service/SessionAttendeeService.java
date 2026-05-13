package com.yoevent.event_service.service;

import com.yoevent.event_service.dto.SessionAttendeeRequest;
import com.yoevent.event_service.dto.SessionAttendeeResponse;
import com.yoevent.event_service.entity.SessionAttendee;
import com.yoevent.event_service.mapper.SessionAttendeeMapper;
import com.yoevent.event_service.repository.SessionAttendeeRepository;
import com.yoevent.event_service.exception.ResourceNotFoundException;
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
        SessionAttendee savedEntity = repository.save(entity);
        return SessionAttendeeMapper.toDto(savedEntity);
    }

    public SessionAttendeeResponse update(UUID id, SessionAttendeeRequest request) {
        SessionAttendee existing = repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("SessionAttendee not found with id: " + id));
        
        SessionAttendee updatedEntity = SessionAttendeeMapper.toEntity(request);
        updatedEntity.setId(id);
        // keep old created_at etc.
        
        return SessionAttendeeMapper.toDto(repository.save(updatedEntity));
    }

    public void deleteById(UUID id) {
        if (!repository.existsById(id)) {
            throw new ResourceNotFoundException("SessionAttendee not found with id: " + id);
        }
        repository.deleteById(id);
    }
}
