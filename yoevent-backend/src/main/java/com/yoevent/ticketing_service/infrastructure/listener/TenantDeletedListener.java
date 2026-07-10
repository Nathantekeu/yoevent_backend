package com.yoevent.ticketing_service.infrastructure.listener;

import com.yoevent.events.TenantDeletedEvent;
import com.yoevent.ticketing_service.infrastructure.persistence.entity.TicketType;
import com.yoevent.ticketing_service.infrastructure.persistence.repository.TicketTypeRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Component("ticketingTenantDeletedListener")
@RequiredArgsConstructor
@Slf4j
public class TenantDeletedListener {

    private final TicketTypeRepository ticketTypeRepository;

    @EventListener
    @Transactional
    public void handleTenantDeleted(TenantDeletedEvent event) {
        try {
            UUID tenantId = UUID.fromString(event.getTenantId());
            List<TicketType> ticketTypes = ticketTypeRepository.findByTenantId(tenantId);
            ticketTypes.forEach(t -> t.setIsActive(false));
            ticketTypeRepository.saveAll(ticketTypes);
            log.info("Deactivated {} ticket types for tenant {}", ticketTypes.size(), tenantId);
        } catch (Exception e) {
            log.error("Failed to process tenant-deleted event: {}", event, e);
        }
    }
}
