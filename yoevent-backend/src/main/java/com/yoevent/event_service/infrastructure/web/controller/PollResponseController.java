package com.yoevent.event_service.infrastructure.web.controller;

import com.yoevent.event_service.domain.port.in.PollResponseUseCase;
import com.yoevent.event_service.infrastructure.persistence.entity.PollResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/poll-responses")
@RequiredArgsConstructor
public class PollResponseController {

    private final PollResponseUseCase pollResponseUseCase;

    @GetMapping
    public ResponseEntity<List<PollResponse>> getAll() {
        return ResponseEntity.ok(pollResponseUseCase.findAll());
    }

    @GetMapping("/{id}")
    public ResponseEntity<PollResponse> getById(@PathVariable UUID id) {
        return pollResponseUseCase.findById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @PostMapping
    public ResponseEntity<PollResponse> create(@RequestBody PollResponse entity) {
        return ResponseEntity.ok(pollResponseUseCase.save(entity));
    }

    @PutMapping("/{id}")
    public ResponseEntity<PollResponse> update(@PathVariable UUID id, @RequestBody PollResponse entity) {
        return ResponseEntity.ok(pollResponseUseCase.save(entity));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable UUID id) {
        pollResponseUseCase.deleteById(id);
        return ResponseEntity.noContent().build();
    }
}
