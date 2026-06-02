package com.yoevent.event_service.application.service;

import com.yoevent.event_service.infrastructure.web.dto.AnnouncementRequest;
import com.yoevent.event_service.infrastructure.web.dto.AnnouncementResponse;
import com.yoevent.event_service.infrastructure.persistence.entity.Announcement;
import com.yoevent.event_service.infrastructure.web.mapper.AnnouncementMapper;
import com.yoevent.event_service.infrastructure.persistence.repository.AnnouncementRepository;
import com.yoevent.event_service.infrastructure.exception.ResourceNotFoundException;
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
        Announcement saved_entity = repository.save(entity);
        return AnnouncementMapper.toDto(saved_entity);
    }

    public AnnouncementResponse update(UUID id, AnnouncementRequest request) {
        Announcement existing = repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Announcement not found with id: " + id));
        
        Announcement updated_entity = AnnouncementMapper.toEntity(request);
        updated_entity.setAnnouncementId(id);
        // keep old createdAt etc.
        
        return AnnouncementMapper.toDto(repository.save(updated_entity));
    }

    public void deleteById(UUID id) {
        if (!repository.existsById(id)) {
            throw new ResourceNotFoundException("Announcement not found with id: " + id);
        }
        repository.deleteById(id);
    }
}