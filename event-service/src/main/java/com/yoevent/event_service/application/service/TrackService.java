package com.yoevent.event_service.application.service;

import com.yoevent.event_service.infrastructure.web.dto.TrackRequest;
import com.yoevent.event_service.infrastructure.web.dto.TrackResponse;
import com.yoevent.event_service.infrastructure.persistence.entity.Track;
import com.yoevent.event_service.infrastructure.web.mapper.TrackMapper;
import com.yoevent.event_service.infrastructure.persistence.repository.TrackRepository;
import com.yoevent.event_service.infrastructure.exception.ResourceNotFoundException;
import org.springframework.stereotype.Service;
import lombok.RequiredArgsConstructor;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;



@Service
@RequiredArgsConstructor
public class TrackService {

    private final TrackRepository repository;

    public List<TrackResponse> findAll() {
        return repository.findAll().stream()
                .map(TrackMapper::toDto)
                .collect(Collectors.toList());
    }

    public TrackResponse findById(UUID id) {
        Track entity = repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Track not found with id: " + id));
        return TrackMapper.toDto(entity);
    }

    public TrackResponse save(TrackRequest request) {
        Track entity = TrackMapper.toEntity(request);
        Track saved_entity = repository.save(entity);
        return TrackMapper.toDto(saved_entity);
    }

    public TrackResponse update(UUID id, TrackRequest request) {
        Track existing = repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Track not found with id: " + id));
        
        Track updated_entity = TrackMapper.toEntity(request);
        updated_entity.setTrackId(id);
        // keep old createdAt etc.
        
        return TrackMapper.toDto(repository.save(updated_entity));
    }

    public void deleteById(UUID id) {
        if (!repository.existsById(id)) {
            throw new ResourceNotFoundException("Track not found with id: " + id);
        }
        repository.deleteById(id);
    }
}