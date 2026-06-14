package com.yoevent.event_service.infrastructure.web.controller;

import com.yoevent.common.tenant.TenantGuard;
import com.yoevent.event_service.domain.port.in.EventUseCase;
import com.yoevent.event_service.application.exception.BadRequestException;
import com.yoevent.event_service.application.dto.EventRequest;
import com.yoevent.event_service.application.dto.EventResponse;
import com.yoevent.event_service.application.dto.PagedResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/events")
@RequiredArgsConstructor
public class EventController {

    private final EventUseCase eventUseCase;

    @GetMapping
    public ResponseEntity<PagedResponse<EventResponse>> getAll(
            @RequestParam(value = "page", defaultValue = "0") int page,
            @RequestParam(value = "size", defaultValue = "20") int size) {
        Pageable pageable = PageRequest.of(Math.max(page, 0), size < 1 ? 20 : size);
        return ResponseEntity.ok(PagedResponse.from(eventUseCase.findAll(pageable)));
    }

    @GetMapping("/mine")
    public ResponseEntity<List<EventResponse>> getMyTenantEvents() {
        return ResponseEntity.ok(eventUseCase.findByTenantId(TenantGuard.currentTenantUuid()));
    }

    @GetMapping("/{id}")
    public ResponseEntity<EventResponse> getById(@PathVariable UUID id) {
        return ResponseEntity.ok(eventUseCase.findById(id));
    }

    @PostMapping
    public ResponseEntity<EventResponse> create(
            @Valid @RequestBody EventRequest request,
            @RequestHeader(value = "X-Plan-Tier", required = false) String planTier) {
        return new ResponseEntity<>(eventUseCase.save(request, planTier), HttpStatus.CREATED);
    }

    @PutMapping("/{id}")
    public ResponseEntity<EventResponse> update(
            @PathVariable UUID id,
            @Valid @RequestBody EventRequest request,
            @RequestHeader(value = "X-Plan-Tier", required = false) String planTier) {
        return ResponseEntity.ok(eventUseCase.update(id, request, planTier));
    }

    @PatchMapping("/{id}/cancel")
    public ResponseEntity<EventResponse> cancel(@PathVariable UUID id) {
        return ResponseEntity.ok(eventUseCase.cancelEvent(id));
    }

    @PatchMapping("/{id}/publish")
    public ResponseEntity<EventResponse> publish(@PathVariable UUID id) {
        return ResponseEntity.ok(eventUseCase.publishEvent(id));
    }

    @PostMapping("/{id}/clone")
    public ResponseEntity<EventResponse> clone(@PathVariable UUID id) {
        return new ResponseEntity<>(eventUseCase.cloneEvent(id), HttpStatus.CREATED);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable UUID id) {
        eventUseCase.deleteById(id);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/{id}/cover-image")
    public ResponseEntity<Map<String, String>> uploadCoverImage(
            @PathVariable UUID id,
            @RequestParam("file") MultipartFile file) {

        String url;
        try {
            url = eventUseCase.uploadCoverImage(id, file.getInputStream(), file.getOriginalFilename());
        } catch (IOException e) {
            throw new BadRequestException("Cannot read uploaded file: " + e.getMessage());
        }

        return ResponseEntity.ok(Map.of("url", url));
    }

    @PostMapping("/upload-image")
    public ResponseEntity<Map<String, String>> uploadImage(
            @RequestParam("file") MultipartFile file) {

        String url;
        try {
            url = eventUseCase.uploadImage(file.getInputStream(), file.getOriginalFilename());
        } catch (IOException e) {
            throw new BadRequestException("Cannot read uploaded file: " + e.getMessage());
        }

        return ResponseEntity.ok(Map.of("url", url));
    }
}
