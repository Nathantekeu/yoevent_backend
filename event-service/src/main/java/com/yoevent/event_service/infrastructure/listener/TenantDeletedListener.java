package com.yoevent.event_service.infrastructure.listener;

import com.yoevent.event_service.infrastructure.persistence.entity.Event;
import com.yoevent.event_service.infrastructure.persistence.repository.EventRepository;
import com.yoevent.event_service.infrastructure.persistence.repository.SavedEventRepository;
import com.yoevent.events.EventJsonMapper;
import com.yoevent.events.KafkaTopics;
import com.yoevent.events.TenantDeletedEvent;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Component
@RequiredArgsConstructor
@Slf4j
public class TenantDeletedListener {

    private final EventRepository eventRepository;
    private final SavedEventRepository savedEventRepository;

    @KafkaListener(topics = KafkaTopics.TENANT_DELETED, groupId = "event-service-group")
    @Transactional
    public void handleTenantDeleted(String payload) {
        try {
            TenantDeletedEvent event = EventJsonMapper.fromJson(payload, TenantDeletedEvent.class);
            UUID tenantId = UUID.fromString(event.getTenantId());
            savedEventRepository.deleteByTenantId(tenantId);
            List<Event> events = eventRepository.findByTenantId(tenantId);
            LocalDateTime now = LocalDateTime.now();
            events.forEach(e -> e.setDeletedAt(now));
            eventRepository.saveAll(events);
            log.info("Soft-deleted {} events and purged saved-event bookmarks for tenant {}", events.size(), tenantId);
        } catch (Exception e) {
            log.error("Failed to process tenant-deleted payload: {}", payload, e);
        }
    }
}
