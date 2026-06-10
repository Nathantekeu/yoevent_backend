package com.yoevent.notification_service.infrastructure.web.controller;

import com.yoevent.notification_service.domain.port.in.EmailCampaignUseCase;
import com.yoevent.notification_service.infrastructure.web.dto.EmailCampaignRequest;
import com.yoevent.notification_service.infrastructure.web.dto.EmailCampaignResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/emailcampaigns")
@RequiredArgsConstructor
public class EmailCampaignController {

    private final EmailCampaignUseCase emailCampaignUseCase;

    @GetMapping
    public ResponseEntity<List<EmailCampaignResponse>> getAll() {
        return ResponseEntity.ok(emailCampaignUseCase.findAll());
    }

    @GetMapping("/{id}")
    public ResponseEntity<EmailCampaignResponse> getById(@PathVariable UUID id) {
        return ResponseEntity.ok(emailCampaignUseCase.findById(id));
    }

    @PostMapping
    public ResponseEntity<EmailCampaignResponse> create(@RequestBody EmailCampaignRequest request) {
        return new ResponseEntity<>(emailCampaignUseCase.save(request), HttpStatus.CREATED);
    }

    @PutMapping("/{id}")
    public ResponseEntity<EmailCampaignResponse> update(@PathVariable UUID id, @RequestBody EmailCampaignRequest request) {
        return ResponseEntity.ok(emailCampaignUseCase.update(id, request));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable UUID id) {
        emailCampaignUseCase.deleteById(id);
        return ResponseEntity.noContent().build();
    }
}
