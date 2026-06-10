package com.yoevent.notification_service.infrastructure.persistence.adapter;

import com.yoevent.notification_service.domain.model.Notification;
import com.yoevent.notification_service.domain.port.out.NotificationRepositoryPort;
import com.yoevent.notification_service.infrastructure.persistence.repository.NotificationRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;

@Component
@RequiredArgsConstructor
public class JpaNotificationRepositoryAdapter implements NotificationRepositoryPort {

    private final NotificationRepository repository;

    @Override
    public Optional<Notification> findById(UUID id) {
        return repository.findById(id).map(this::toDomain);
    }

    @Override
    public List<Notification> findAll() {
        return repository.findAll().stream().map(this::toDomain).collect(Collectors.toList());
    }

    @Override
    public Notification save(Notification notification) {
        return toDomain(repository.save(toEntity(notification)));
    }

    @Override
    public void deleteById(UUID id) {
        repository.deleteById(id);
    }

    @Override
    public boolean existsById(UUID id) {
        return repository.existsById(id);
    }

    private Notification toDomain(com.yoevent.notification_service.infrastructure.persistence.entity.Notification e) {
        return Notification.builder()
                .notificationId(e.getNotificationId())
                .tenantId(e.getTenantId())
                .userId(e.getUserId())
                .type(e.getType())
                .title(e.getTitle())
                .message(e.getMessage())
                .isRead(e.getIsRead())
                .sentAt(e.getSentAt())
                .build();
    }

    private com.yoevent.notification_service.infrastructure.persistence.entity.Notification toEntity(Notification d) {
        return com.yoevent.notification_service.infrastructure.persistence.entity.Notification.builder()
                .notificationId(d.getNotificationId())
                .tenantId(d.getTenantId())
                .userId(d.getUserId())
                .type(d.getType())
                .title(d.getTitle())
                .message(d.getMessage())
                .isRead(d.getIsRead())
                .sentAt(d.getSentAt())
                .build();
    }
}
