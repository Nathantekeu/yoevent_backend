package com.yoevent.ticketing_service.infrastructure.web.controller;

import com.yoevent.ticketing_service.infrastructure.web.dto.TicketTypeRequest;
import com.yoevent.ticketing_service.infrastructure.web.dto.TicketTypeResponse;
import com.yoevent.ticketing_service.application.service.TicketTypeService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;
import java.util.UUID;



@RestController
@RequestMapping("/api/v1/tickettypes")
@RequiredArgsConstructor
public class TicketTypeController {

    private final TicketTypeService service;

    @GetMapping
    public ResponseEntity<List<TicketTypeResponse>> getAll() {
        return ResponseEntity.ok(service.findAll());
    }

    @GetMapping("/{id}")
    public ResponseEntity<TicketTypeResponse> getById(@PathVariable UUID id) {
        return ResponseEntity.ok(service.findById(id));
    }

    @PostMapping
    public ResponseEntity<TicketTypeResponse> create(@RequestBody TicketTypeRequest request) {
        return new ResponseEntity<>(service.save(request), HttpStatus.CREATED);
    }

    @PutMapping("/{id}")
    public ResponseEntity<TicketTypeResponse> update(@PathVariable UUID id, @RequestBody TicketTypeRequest request) {
        return ResponseEntity.ok(service.update(id, request));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable UUID id) {
        service.deleteById(id);
        return ResponseEntity.noContent().build();
    }
}