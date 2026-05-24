package com.yoevent.event_service.controller;

import com.yoevent.event_service.dto.EventRequest;
import com.yoevent.event_service.dto.EventResponse;
import com.yoevent.event_service.repository.EventRepository;
import com.yoevent.event_service.service.CloudinaryService;
import com.yoevent.event_service.service.EventService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/events")
@RequiredArgsConstructor
public class EventController {

    private final EventService service;
    private final CloudinaryService cloudinaryService;
    private final EventRepository eventRepository;

    @GetMapping
    public ResponseEntity<List<EventResponse>> getAll() {
        return ResponseEntity.ok(service.findAll());
    }

    @GetMapping("/tenant/{tenantId}")
    public ResponseEntity<List<EventResponse>> getByTenant(@PathVariable UUID tenantId) {
        return ResponseEntity.ok(service.findByTenantId(tenantId));
    }

    @GetMapping("/{id}")
    public ResponseEntity<EventResponse> getById(@PathVariable UUID id) {
        return ResponseEntity.ok(service.findById(id));
    }

    @PostMapping
    public ResponseEntity<EventResponse> create(
            @RequestBody EventRequest request,
            @RequestHeader(value = "X-Plan-Tier", required = false) String planTier) {
        return new ResponseEntity<>(service.save(request, planTier), HttpStatus.CREATED);
    }

    @PutMapping("/{id}")
    public ResponseEntity<EventResponse> update(
            @PathVariable UUID id,
            @RequestBody EventRequest request,
            @RequestHeader(value = "X-Plan-Tier", required = false) String planTier) {
        return ResponseEntity.ok(service.update(id, request, planTier));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable UUID id) {
        service.deleteById(id);
        return ResponseEntity.noContent().build();
    }

    /** Upload event cover image and persist the Cloudinary URL. */
    @PostMapping("/{id}/cover-image")
    public ResponseEntity<Map<String, String>> uploadCoverImage(
            @PathVariable UUID id,
            @RequestParam("file") MultipartFile file) {

        com.yoevent.event_service.entity.Event event = eventRepository.findById(id)
                .orElseThrow(() -> new com.yoevent.event_service.exception.ResourceNotFoundException("Event not found: " + id));

        String url = cloudinaryService.upload(file, "events/covers");
        event.setCoverImage(url);
        eventRepository.save(event);

        return ResponseEntity.ok(Map.of("url", url));
    }
}
