package com.yoevent.event_service.service;

import com.yoevent.event_service.dto.AnnouncementRequest;
import com.yoevent.event_service.dto.AnnouncementResponse;
import com.yoevent.event_service.entity.Announcement;
import com.yoevent.event_service.mapper.AnnouncementMapper;
import com.yoevent.event_service.repository.AnnouncementRepository;
import com.yoevent.event_service.exception.ResourceNotFoundException;
import org.springframework.stereotype.Service;
import lombok.RequiredArgsConstructor;

import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class AnnouncementService {

    private final AnnouncementRepository repository;

    public List<AnnouncementResponse> findAll() {
        return repository.findAll().stream()
                .map(AnnouncementMapper::toDto)
                .collect(Collectors.toList());
    }

    public AnnouncementResponse findById(UUID id) {
        Announcement entity = repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Announcement not found with id: " + id));
        return AnnouncementMapper.toDto(entity);
    }

    public AnnouncementResponse save(AnnouncementRequest request) {
        Announcement entity = AnnouncementMapper.toEntity(request);
        Announcement savedEntity = repository.save(entity);
        return AnnouncementMapper.toDto(savedEntity);
    }

    public AnnouncementResponse update(UUID id, AnnouncementRequest request) {
        Announcement existing = repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Announcement not found with id: " + id));
        
        Announcement updatedEntity = AnnouncementMapper.toEntity(request);
        updatedEntity.setAnnouncementId(id);
        // keep old created_at etc.
        
        return AnnouncementMapper.toDto(repository.save(updatedEntity));
    }

    public void deleteById(UUID id) {
        if (!repository.existsById(id)) {
            throw new ResourceNotFoundException("Announcement not found with id: " + id);
        }
        repository.deleteById(id);
    }
}
