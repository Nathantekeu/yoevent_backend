package com.yoevent.notification_service.infrastructure.web.controller;

import com.yoevent.notification_service.domain.port.in.InvitationUseCase;
import com.yoevent.notification_service.infrastructure.web.dto.InvitationRequest;
import com.yoevent.notification_service.infrastructure.web.dto.InvitationResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/invitations")
@RequiredArgsConstructor
public class InvitationController {

    private final InvitationUseCase invitationUseCase;

    @GetMapping
    public ResponseEntity<List<InvitationResponse>> getAll() {
        return ResponseEntity.ok(invitationUseCase.findAll());
    }

    @GetMapping("/{id}")
    public ResponseEntity<InvitationResponse> getById(@PathVariable UUID id) {
        return ResponseEntity.ok(invitationUseCase.findById(id));
    }

    @PostMapping
    public ResponseEntity<InvitationResponse> create(@RequestBody InvitationRequest request) {
        return new ResponseEntity<>(invitationUseCase.save(request), HttpStatus.CREATED);
    }

    @PutMapping("/{id}")
    public ResponseEntity<InvitationResponse> update(@PathVariable UUID id, @RequestBody InvitationRequest request) {
        return ResponseEntity.ok(invitationUseCase.update(id, request));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable UUID id) {
        invitationUseCase.deleteById(id);
        return ResponseEntity.noContent().build();
    }
}
