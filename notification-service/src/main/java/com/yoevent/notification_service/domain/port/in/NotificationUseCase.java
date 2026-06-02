package com.yoevent.notification_service.domain.port.in;

import com.yoevent.notification_service.infrastructure.web.dto.NotificationRequest;
import com.yoevent.notification_service.infrastructure.web.dto.NotificationResponse;
import com.yoevent.notification_service.infrastructure.persistence.entity.Notification;
import com.yoevent.notification_service.infrastructure.web.mapper.NotificationMapper;
import com.yoevent.notification_service.infrastructure.persistence.repository.NotificationRepository;
import com.yoevent.notification_service.infrastructure.exception.ResourceNotFoundException;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

/**
 * Input port (use case): NotificationUseCase.
 * Implemented by the application service NotificationService.
 */
public interface NotificationUseCase {

    List<NotificationResponse> findAll();
    NotificationResponse findById(UUID id);
    NotificationResponse save(NotificationRequest request);
    NotificationResponse update(UUID id, NotificationRequest request);
    void deleteById(UUID id);
}
