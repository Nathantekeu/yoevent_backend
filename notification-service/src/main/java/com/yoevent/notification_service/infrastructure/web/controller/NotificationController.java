package com.yoevent.notification_service.infrastructure.web.controller;

import com.yoevent.notification_service.domain.port.in.NotificationUseCase;
import com.yoevent.notification_service.infrastructure.web.dto.NotificationRequest;
import com.yoevent.notification_service.infrastructure.web.dto.NotificationResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/notifications")
@RequiredArgsConstructor
public class NotificationController {

    private final NotificationUseCase notificationUseCase;

    @GetMapping
    public ResponseEntity<List<NotificationResponse>> getAll() {
        return ResponseEntity.ok(notificationUseCase.findAll());
    }

    @GetMapping("/{id}")
    public ResponseEntity<NotificationResponse> getById(@PathVariable UUID id) {
        return ResponseEntity.ok(notificationUseCase.findById(id));
    }

    @PostMapping
    public ResponseEntity<NotificationResponse> create(@RequestBody NotificationRequest request) {
        return new ResponseEntity<>(notificationUseCase.save(request), HttpStatus.CREATED);
    }

    @PutMapping("/{id}")
    public ResponseEntity<NotificationResponse> update(@PathVariable UUID id, @RequestBody NotificationRequest request) {
        return ResponseEntity.ok(notificationUseCase.update(id, request));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable UUID id) {
        notificationUseCase.deleteById(id);
        return ResponseEntity.noContent().build();
    }
}
