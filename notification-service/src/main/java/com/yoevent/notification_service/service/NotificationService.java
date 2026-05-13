package com.yoevent.notification_service.service;

import com.yoevent.notification_service.dto.NotificationRequest;
import com.yoevent.notification_service.dto.NotificationResponse;
import com.yoevent.notification_service.entity.Notification;
import com.yoevent.notification_service.mapper.NotificationMapper;
import com.yoevent.notification_service.repository.NotificationRepository;
import com.yoevent.notification_service.exception.ResourceNotFoundException;
import org.springframework.stereotype.Service;
import lombok.RequiredArgsConstructor;

import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class NotificationService {

    private final NotificationRepository repository;

    public List<NotificationResponse> findAll() {
        return repository.findAll().stream()
                .map(NotificationMapper::toDto)
                .collect(Collectors.toList());
    }

    public NotificationResponse findById(UUID id) {
        Notification entity = repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Notification not found with id: " + id));
        return NotificationMapper.toDto(entity);
    }

    public NotificationResponse save(NotificationRequest request) {
        Notification entity = NotificationMapper.toEntity(request);
        Notification savedEntity = repository.save(entity);
        return NotificationMapper.toDto(savedEntity);
    }

    public NotificationResponse update(UUID id, NotificationRequest request) {
        Notification existing = repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Notification not found with id: " + id));
        
        Notification updatedEntity = NotificationMapper.toEntity(request);
        updatedEntity.setNotificationId(id);
        // keep old created_at etc.
        
        return NotificationMapper.toDto(repository.save(updatedEntity));
    }

    public void deleteById(UUID id) {
        if (!repository.existsById(id)) {
            throw new ResourceNotFoundException("Notification not found with id: " + id);
        }
        repository.deleteById(id);
    }
}
