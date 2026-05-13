package com.yoevent.event_service.service;

import com.yoevent.event_service.dto.TrackRequest;
import com.yoevent.event_service.dto.TrackResponse;
import com.yoevent.event_service.entity.Track;
import com.yoevent.event_service.mapper.TrackMapper;
import com.yoevent.event_service.repository.TrackRepository;
import com.yoevent.event_service.exception.ResourceNotFoundException;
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
        Track savedEntity = repository.save(entity);
        return TrackMapper.toDto(savedEntity);
    }

    public TrackResponse update(UUID id, TrackRequest request) {
        Track existing = repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Track not found with id: " + id));
        
        Track updatedEntity = TrackMapper.toEntity(request);
        updatedEntity.setTrackId(id);
        // keep old created_at etc.
        
        return TrackMapper.toDto(repository.save(updatedEntity));
    }

    public void deleteById(UUID id) {
        if (!repository.existsById(id)) {
            throw new ResourceNotFoundException("Track not found with id: " + id);
        }
        repository.deleteById(id);
    }
}
