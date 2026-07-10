package com.yoevent.event_service.infrastructure.web.controller;

import com.yoevent.event_service.application.dto.PagedResponse;
import com.yoevent.event_service.application.util.PageUtil;
import com.yoevent.event_service.infrastructure.web.dto.SavedEventRequest;
import com.yoevent.event_service.infrastructure.web.dto.SavedEventResponse;
import com.yoevent.event_service.domain.port.in.SavedEventUseCase;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;
import java.util.UUID;



@RestController
@RequestMapping("/api/v1/saved-events")
@RequiredArgsConstructor
public class SavedEventController {

    private final SavedEventUseCase service;

    @GetMapping("/user/{userId}")
    public ResponseEntity<PagedResponse<SavedEventResponse>> getByUserId(
            @PathVariable UUID userId,
            @RequestParam(value = "page", defaultValue = "0") int page,
            @RequestParam(value = "size", defaultValue = "20") int size) {
        return ResponseEntity.ok(PagedResponse.from(service.findByUserId(userId, PageUtil.resolve(page, size))));
    }

    @PostMapping
    public ResponseEntity<SavedEventResponse> create(@Valid @RequestBody SavedEventRequest request) {
        return new ResponseEntity<>(service.save(request), HttpStatus.CREATED);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable UUID id) {
        service.deleteById(id);
        return ResponseEntity.noContent().build();
    }

    @DeleteMapping("/user/{userId}/event/{eventId}")
    public ResponseEntity<Void> deleteByUserAndEvent(@PathVariable UUID userId, @PathVariable UUID eventId) {
        service.deleteByUserIdAndEventId(userId, eventId);
        return ResponseEntity.noContent().build();
    }
}