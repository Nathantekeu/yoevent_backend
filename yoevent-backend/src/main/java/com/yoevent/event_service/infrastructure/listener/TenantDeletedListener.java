package com.yoevent.event_service.infrastructure.listener;

import com.yoevent.event_service.infrastructure.persistence.entity.Event;
import com.yoevent.event_service.infrastructure.persistence.repository.EventRepository;
import com.yoevent.event_service.infrastructure.persistence.repository.SavedEventRepository;
import com.yoevent.events.TenantDeletedEvent;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Component("eventTenantDeletedListener")
@RequiredArgsConstructor
@Slf4j
public class TenantDeletedListener {

    private final EventRepository eventRepository;
    private final SavedEventRepository savedEventRepository;

    @EventListener
    @Transactional
    public void handleTenantDeleted(TenantDeletedEvent event) {
        try {
            UUID tenantId = UUID.fromString(event.getTenantId());
            savedEventRepository.deleteByTenantId(tenantId);
            List<Event> events = eventRepository.findByTenantId(tenantId);
            LocalDateTime now = LocalDateTime.now();
            events.forEach(e -> e.setDeletedAt(now));
            eventRepository.saveAll(events);
            log.info("Soft-deleted {} events and purged saved-event bookmarks for tenant {}", events.size(), tenantId);
        } catch (Exception e) {
            log.error("Failed to process tenant-deleted event: {}", event, e);
        }
    }
}
