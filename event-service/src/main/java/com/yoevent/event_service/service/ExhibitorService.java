package com.yoevent.event_service.service;

import com.yoevent.event_service.dto.ExhibitorRequest;
import com.yoevent.event_service.dto.ExhibitorResponse;
import com.yoevent.event_service.entity.Exhibitor;
import com.yoevent.event_service.mapper.ExhibitorMapper;
import com.yoevent.event_service.repository.ExhibitorRepository;
import com.yoevent.event_service.exception.ResourceNotFoundException;
import org.springframework.stereotype.Service;
import lombok.RequiredArgsConstructor;

import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ExhibitorService {

    private final ExhibitorRepository repository;

    public List<ExhibitorResponse> findAll() {
        return repository.findAll().stream()
                .map(ExhibitorMapper::toDto)
                .collect(Collectors.toList());
    }

    public ExhibitorResponse findById(UUID id) {
        Exhibitor entity = repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Exhibitor not found with id: " + id));
        return ExhibitorMapper.toDto(entity);
    }

    public ExhibitorResponse save(ExhibitorRequest request) {
        Exhibitor entity = ExhibitorMapper.toEntity(request);
        Exhibitor savedEntity = repository.save(entity);
        return ExhibitorMapper.toDto(savedEntity);
    }

    public ExhibitorResponse update(UUID id, ExhibitorRequest request) {
        Exhibitor existing = repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Exhibitor not found with id: " + id));
        
        Exhibitor updatedEntity = ExhibitorMapper.toEntity(request);
        updatedEntity.setExhibitorId(id);
        // keep old created_at etc.
        
        return ExhibitorMapper.toDto(repository.save(updatedEntity));
    }

    public void deleteById(UUID id) {
        if (!repository.existsById(id)) {
            throw new ResourceNotFoundException("Exhibitor not found with id: " + id);
        }
        repository.deleteById(id);
    }
}
