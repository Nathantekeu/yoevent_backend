package com.yoevent.event_service.infrastructure.web.controller;

import com.yoevent.event_service.application.dto.PagedResponse;
import com.yoevent.event_service.application.util.PageUtil;
import com.yoevent.event_service.infrastructure.web.dto.SessionRequest;
import com.yoevent.event_service.infrastructure.web.dto.SessionResponse;
import com.yoevent.event_service.domain.port.in.SessionUseCase;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;
import java.util.UUID;



@RestController
@RequestMapping("/api/v1/sessions")
@RequiredArgsConstructor
public class SessionController {

    private final SessionUseCase service;

    @GetMapping
    public ResponseEntity<PagedResponse<SessionResponse>> getAll(
            @RequestParam(value = "page", defaultValue = "0") int page,
            @RequestParam(value = "size", defaultValue = "20") int size) {
        return ResponseEntity.ok(PagedResponse.from(service.findAll(PageUtil.resolve(page, size))));
    }

    @GetMapping("/{id}")
    public ResponseEntity<SessionResponse> getById(@PathVariable UUID id) {
        return ResponseEntity.ok(service.findById(id));
    }

    @PostMapping
    public ResponseEntity<SessionResponse> create(@Valid @RequestBody SessionRequest request) {
        return new ResponseEntity<>(service.save(request), HttpStatus.CREATED);
    }

    @PutMapping("/{id}")
    public ResponseEntity<SessionResponse> update(@PathVariable UUID id, @Valid @RequestBody SessionRequest request) {
        return ResponseEntity.ok(service.update(id, request));
    }

    @GetMapping("/location/{locationId}")
    public ResponseEntity<List<SessionResponse>> getByLocation(@PathVariable UUID locationId) {
        return ResponseEntity.ok(service.findByLocationId(locationId));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable UUID id) {
        service.deleteById(id);
        return ResponseEntity.noContent().build();
    }
}