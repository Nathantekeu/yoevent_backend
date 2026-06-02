package com.yoevent.event_service.infrastructure.web.controller;

import com.yoevent.event_service.infrastructure.web.dto.EventCategoryRequest;
import com.yoevent.event_service.infrastructure.web.dto.EventCategoryResponse;
import com.yoevent.event_service.application.service.EventCategoryService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;
import java.util.UUID;



@RestController
@RequestMapping("/api/v1/eventcategorys")
@RequiredArgsConstructor
public class EventCategoryController {

    private final EventCategoryService service;

    @GetMapping
    public ResponseEntity<List<EventCategoryResponse>> getAll() {
        return ResponseEntity.ok(service.findAll());
    }

    @GetMapping("/{id}")
    public ResponseEntity<EventCategoryResponse> getById(@PathVariable UUID id) {
        return ResponseEntity.ok(service.findById(id));
    }

    @PostMapping
    public ResponseEntity<EventCategoryResponse> create(@RequestBody EventCategoryRequest request) {
        return new ResponseEntity<>(service.save(request), HttpStatus.CREATED);
    }

    @PutMapping("/{id}")
    public ResponseEntity<EventCategoryResponse> update(@PathVariable UUID id, @RequestBody EventCategoryRequest request) {
        return ResponseEntity.ok(service.update(id, request));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable UUID id) {
        service.deleteById(id);
        return ResponseEntity.noContent().build();
    }
}