package com.yoevent.event_service.infrastructure.web.controller;

import com.yoevent.event_service.infrastructure.persistence.entity.PollResponse;
import com.yoevent.event_service.application.service.PollResponseService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import lombok.RequiredArgsConstructor;
import java.util.List;
import java.util.UUID;


@RestController
@RequestMapping("/api/v1/poll-responses")
@RequiredArgsConstructor
public class PollResponseController {

    private final PollResponseService service;

    @GetMapping
    public ResponseEntity<List<PollResponse>> getAll() {
        return ResponseEntity.ok(service.findAll());
    }

    @GetMapping("/{id}")
    public ResponseEntity<PollResponse> getById(@PathVariable UUID id) {
        return service.findById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @PostMapping
    public ResponseEntity<PollResponse> create(@RequestBody PollResponse entity) {
        return ResponseEntity.ok(service.save(entity));
    }

    @PutMapping("/{id}")
    public ResponseEntity<PollResponse> update(@PathVariable UUID id, @RequestBody PollResponse entity) {
        // Basic update - assumes ID is set correctly by client or mapped here
        return ResponseEntity.ok(service.save(entity));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable UUID id) {
        service.deleteById(id);
        return ResponseEntity.noContent().build();
    }
}