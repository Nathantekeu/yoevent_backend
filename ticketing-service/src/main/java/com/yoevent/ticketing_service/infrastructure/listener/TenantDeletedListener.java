package com.yoevent.ticketing_service.infrastructure.listener;

import com.yoevent.events.EventJsonMapper;
import com.yoevent.events.KafkaTopics;
import com.yoevent.events.TenantDeletedEvent;
import com.yoevent.ticketing_service.infrastructure.persistence.entity.TicketType;
import com.yoevent.ticketing_service.infrastructure.persistence.repository.TicketTypeRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Component
@RequiredArgsConstructor
@Slf4j
public class TenantDeletedListener {

    private final TicketTypeRepository ticketTypeRepository;

    @KafkaListener(topics = KafkaTopics.TENANT_DELETED, groupId = "ticketing-service-group")
    @Transactional
    public void handleTenantDeleted(String payload) {
        try {
            TenantDeletedEvent event = EventJsonMapper.fromJson(payload, TenantDeletedEvent.class);
            UUID tenantId = UUID.fromString(event.getTenantId());
            List<TicketType> ticketTypes = ticketTypeRepository.findByTenantId(tenantId);
            ticketTypes.forEach(t -> t.setIsActive(false));
            ticketTypeRepository.saveAll(ticketTypes);
            log.info("Deactivated {} ticket types for tenant {}", ticketTypes.size(), tenantId);
        } catch (Exception e) {
            log.error("Failed to process tenant-deleted payload: {}", payload, e);
        }
    }
}
