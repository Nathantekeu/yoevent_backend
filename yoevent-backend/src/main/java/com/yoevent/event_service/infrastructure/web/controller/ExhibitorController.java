package com.yoevent.event_service.infrastructure.web.controller;

import com.yoevent.event_service.application.dto.PagedResponse;
import com.yoevent.event_service.application.util.PageUtil;
import jakarta.validation.Valid;
import com.yoevent.event_service.infrastructure.web.dto.ExhibitorRequest;
import com.yoevent.event_service.infrastructure.web.dto.ExhibitorResponse;
import com.yoevent.event_service.domain.port.in.ExhibitorUseCase;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;
import java.util.UUID;



@RestController
@RequestMapping("/api/v1/exhibitors")
@RequiredArgsConstructor
public class ExhibitorController {

    private final ExhibitorUseCase service;

    @GetMapping
    public ResponseEntity<PagedResponse<ExhibitorResponse>> getAll(
            @RequestParam(value = "page", defaultValue = "0") int page,
            @RequestParam(value = "size", defaultValue = "20") int size) {
        return ResponseEntity.ok(PagedResponse.from(service.findAll(PageUtil.resolve(page, size))));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ExhibitorResponse> getById(@PathVariable UUID id) {
        return ResponseEntity.ok(service.findById(id));
    }

    @PostMapping
    public ResponseEntity<ExhibitorResponse> create(@Valid @RequestBody ExhibitorRequest request) {
        return new ResponseEntity<>(service.save(request), HttpStatus.CREATED);
    }

    @PutMapping("/{id}")
    public ResponseEntity<ExhibitorResponse> update(@PathVariable UUID id, @Valid @RequestBody ExhibitorRequest request) {
        return ResponseEntity.ok(service.update(id, request));
    }

    @GetMapping("/location/{locationId}")
    public ResponseEntity<List<ExhibitorResponse>> getByLocation(@PathVariable UUID locationId) {
        return ResponseEntity.ok(service.findByLocationId(locationId));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable UUID id) {
        service.deleteById(id);
        return ResponseEntity.noContent().build();
    }
}