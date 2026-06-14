package com.yoevent.event_service.infrastructure.web.controller;

import com.yoevent.event_service.application.dto.PagedResponse;
import com.yoevent.event_service.application.util.PageUtil;
import jakarta.validation.Valid;
import com.yoevent.event_service.infrastructure.web.dto.EventAnalyticsRequest;
import com.yoevent.event_service.infrastructure.web.dto.EventAnalyticsResponse;
import com.yoevent.event_service.domain.port.in.EventAnalyticsUseCase;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;
import java.util.UUID;



@RestController
@RequestMapping("/api/v1/eventanalyticss")
@RequiredArgsConstructor
public class EventAnalyticsController {

    private final EventAnalyticsUseCase service;

    @GetMapping
    public ResponseEntity<PagedResponse<EventAnalyticsResponse>> getAll(
            @RequestParam(value = "page", defaultValue = "0") int page,
            @RequestParam(value = "size", defaultValue = "20") int size) {
        return ResponseEntity.ok(PagedResponse.from(service.findAll(PageUtil.resolve(page, size))));
    }

    @GetMapping("/{id}")
    public ResponseEntity<EventAnalyticsResponse> getById(@PathVariable UUID id) {
        return ResponseEntity.ok(service.findById(id));
    }

    @PostMapping
    public ResponseEntity<EventAnalyticsResponse> create(@Valid @RequestBody EventAnalyticsRequest request) {
        return new ResponseEntity<>(service.save(request), HttpStatus.CREATED);
    }

    @PutMapping("/{id}")
    public ResponseEntity<EventAnalyticsResponse> update(@PathVariable UUID id, @Valid @RequestBody EventAnalyticsRequest request) {
        return ResponseEntity.ok(service.update(id, request));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable UUID id) {
        service.deleteById(id);
        return ResponseEntity.noContent().build();
    }
}