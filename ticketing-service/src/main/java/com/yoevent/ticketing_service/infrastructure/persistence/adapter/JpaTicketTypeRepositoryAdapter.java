package com.yoevent.ticketing_service.infrastructure.persistence.adapter;

import com.yoevent.ticketing_service.domain.model.TicketType;
import com.yoevent.ticketing_service.domain.port.out.TicketTypeRepositoryPort;
import com.yoevent.ticketing_service.infrastructure.persistence.repository.TicketTypeRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;

@Component
@RequiredArgsConstructor
public class JpaTicketTypeRepositoryAdapter implements TicketTypeRepositoryPort {

    private final TicketTypeRepository repository;

    @Override
    public Optional<TicketType> findById(UUID id) {
        return repository.findById(id).map(this::toDomain);
    }

    @Override
    public List<TicketType> findAll() {
        return repository.findAll().stream().map(this::toDomain).collect(Collectors.toList());
    }

    @Override
    public TicketType save(TicketType ticketType) {
        return toDomain(repository.save(toEntity(ticketType)));
    }

    @Override
    public void deleteById(UUID id) {
        repository.deleteById(id);
    }

    @Override
    public boolean existsById(UUID id) {
        return repository.existsById(id);
    }

    @Override
    public List<TicketType> findByEventId(UUID eventId) {
        return repository.findByEventId(eventId).stream().map(this::toDomain).collect(Collectors.toList());
    }

    private TicketType toDomain(com.yoevent.ticketing_service.infrastructure.persistence.entity.TicketType e) {
        return TicketType.builder()
                .ticketId(e.getTicketId())
                .tenantId(e.getTenantId())
                .eventId(e.getEventId())
                .name(e.getName())
                .description(e.getDescription())
                .price(e.getPrice())
                .currency(e.getCurrency())
                .quantityAvailable(e.getQuantityAvailable())
                .quantitySold(e.getQuantitySold())
                .saleStart(e.getSaleStart())
                .saleEnd(e.getSaleEnd())
                .maxPerOrder(e.getMaxPerOrder())
                .locationId(e.getLocationId())
                .build();
    }

    private com.yoevent.ticketing_service.infrastructure.persistence.entity.TicketType toEntity(TicketType d) {
        return com.yoevent.ticketing_service.infrastructure.persistence.entity.TicketType.builder()
                .ticketId(d.getTicketId())
                .tenantId(d.getTenantId())
                .eventId(d.getEventId())
                .name(d.getName())
                .description(d.getDescription())
                .price(d.getPrice())
                .currency(d.getCurrency())
                .quantityAvailable(d.getQuantityAvailable())
                .quantitySold(d.getQuantitySold())
                .saleStart(d.getSaleStart())
                .saleEnd(d.getSaleEnd())
                .maxPerOrder(d.getMaxPerOrder())
                .locationId(d.getLocationId())
                .build();
    }

    @Override
    public List<TicketType> findByLocationId(UUID locationId) {
        return repository.findByLocationId(locationId).stream().map(this::toDomain).collect(Collectors.toList());
    }
}
