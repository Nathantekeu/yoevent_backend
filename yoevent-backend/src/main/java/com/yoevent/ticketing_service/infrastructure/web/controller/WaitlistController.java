package com.yoevent.ticketing_service.infrastructure.web.controller;

import com.yoevent.ticketing_service.domain.port.in.WaitlistUseCase;
import com.yoevent.ticketing_service.infrastructure.web.dto.WaitlistEntryRequest;
import com.yoevent.ticketing_service.infrastructure.web.dto.WaitlistEntryResponse;
import com.yoevent.ticketing_service.infrastructure.web.mapper.WaitlistEntryMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/v1/waitlist")
@RequiredArgsConstructor
public class WaitlistController {

    private final WaitlistUseCase waitlistUseCase;

    @PostMapping
    public ResponseEntity<WaitlistEntryResponse> join(@RequestBody WaitlistEntryRequest request) {
        return new ResponseEntity<>(
                WaitlistEntryMapper.toResponse(waitlistUseCase.join(WaitlistEntryMapper.toDomain(request))),
                HttpStatus.CREATED);
    }

    @GetMapping("/{id}")
    public ResponseEntity<WaitlistEntryResponse> getById(@PathVariable UUID id) {
        return ResponseEntity.ok(WaitlistEntryMapper.toResponse(waitlistUseCase.findById(id)));
    }

    @GetMapping("/event/{eventId}")
    public ResponseEntity<List<WaitlistEntryResponse>> getByEventId(@PathVariable UUID eventId) {
        return ResponseEntity.ok(waitlistUseCase.findByEventId(eventId).stream()
                .map(WaitlistEntryMapper::toResponse)
                .collect(Collectors.toList()));
    }

    @GetMapping("/user/{userId}")
    public ResponseEntity<List<WaitlistEntryResponse>> getByUserId(@PathVariable UUID userId) {
        return ResponseEntity.ok(waitlistUseCase.findByUserId(userId).stream()
                .map(WaitlistEntryMapper::toResponse)
                .collect(Collectors.toList()));
    }

    @PatchMapping("/{id}/notify")
    public ResponseEntity<WaitlistEntryResponse> notify(@PathVariable UUID id) {
        return ResponseEntity.ok(WaitlistEntryMapper.toResponse(waitlistUseCase.notify(id)));
    }

    @PatchMapping("/{id}/convert")
    public ResponseEntity<WaitlistEntryResponse> convert(@PathVariable UUID id) {
        return ResponseEntity.ok(WaitlistEntryMapper.toResponse(waitlistUseCase.convert(id)));
    }

    @GetMapping("/location/{locationId}")
    public ResponseEntity<List<WaitlistEntryResponse>> getByLocation(@PathVariable UUID locationId) {
        return ResponseEntity.ok(waitlistUseCase.findByLocationId(locationId).stream()
                .map(WaitlistEntryMapper::toResponse).collect(Collectors.toList()));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> remove(@PathVariable UUID id) {
        waitlistUseCase.remove(id);
        return ResponseEntity.noContent().build();
    }
}
