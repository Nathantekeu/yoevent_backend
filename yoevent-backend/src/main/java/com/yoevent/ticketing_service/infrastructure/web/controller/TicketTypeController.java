package com.yoevent.ticketing_service.infrastructure.web.controller;

import com.yoevent.ticketing_service.domain.port.in.TicketTypeUseCase;
import com.yoevent.ticketing_service.infrastructure.web.dto.TicketTypeRequest;
import com.yoevent.ticketing_service.infrastructure.web.dto.TicketTypeResponse;
import com.yoevent.ticketing_service.infrastructure.web.mapper.TicketTypeMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/v1/tickettypes")
@RequiredArgsConstructor
public class TicketTypeController {

    private final TicketTypeUseCase ticketTypeUseCase;

    @GetMapping
    public ResponseEntity<List<TicketTypeResponse>> getAll(@RequestParam(required = false) UUID eventId) {
        List<TicketTypeResponse> result = eventId != null
                ? ticketTypeUseCase.findByEventId(eventId).stream().map(TicketTypeMapper::toResponse).collect(Collectors.toList())
                : ticketTypeUseCase.findAll().stream().map(TicketTypeMapper::toResponse).collect(Collectors.toList());
        return ResponseEntity.ok(result);
    }

    @GetMapping("/{id}")
    public ResponseEntity<TicketTypeResponse> getById(@PathVariable UUID id) {
        return ResponseEntity.ok(TicketTypeMapper.toResponse(ticketTypeUseCase.findById(id)));
    }

    @PostMapping
    public ResponseEntity<TicketTypeResponse> create(@RequestBody TicketTypeRequest request) {
        return new ResponseEntity<>(
                TicketTypeMapper.toResponse(ticketTypeUseCase.save(TicketTypeMapper.toDomain(request))),
                HttpStatus.CREATED);
    }

    @PutMapping("/{id}")
    public ResponseEntity<TicketTypeResponse> update(@PathVariable UUID id, @RequestBody TicketTypeRequest request) {
        return ResponseEntity.ok(TicketTypeMapper.toResponse(ticketTypeUseCase.update(id, TicketTypeMapper.toDomain(request))));
    }

    @GetMapping("/location/{locationId}")
    public ResponseEntity<List<TicketTypeResponse>> getByLocation(@PathVariable UUID locationId) {
        return ResponseEntity.ok(ticketTypeUseCase.findByLocationId(locationId).stream()
                .map(TicketTypeMapper::toResponse).collect(Collectors.toList()));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable UUID id) {
        ticketTypeUseCase.deleteById(id);
        return ResponseEntity.noContent().build();
    }
}
