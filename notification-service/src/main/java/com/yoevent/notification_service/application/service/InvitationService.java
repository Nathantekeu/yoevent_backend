package com.yoevent.notification_service.application.service;

import com.yoevent.notification_service.infrastructure.web.dto.InvitationRequest;
import com.yoevent.notification_service.infrastructure.web.dto.InvitationResponse;
import com.yoevent.notification_service.infrastructure.persistence.entity.Invitation;
import com.yoevent.notification_service.infrastructure.web.mapper.InvitationMapper;
import com.yoevent.notification_service.infrastructure.persistence.repository.InvitationRepository;
import com.yoevent.notification_service.infrastructure.exception.ResourceNotFoundException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class InvitationService {

    private final InvitationRepository repository;
    private final JavaMailSender mailSender;

    @Value("${mail.from:noreply@yoevent.com}")
    private String mailFrom;

    @Value("${frontend.url:http://localhost:3000}")
    private String frontendUrl;

    public List<InvitationResponse> findAll() {
        return repository.findAll().stream()
                .map(InvitationMapper::toDto)
                .collect(Collectors.toList());
    }

    public InvitationResponse findById(UUID id) {
        Invitation entity = repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Invitation not found with id: " + id));
        return InvitationMapper.toDto(entity);
    }

    public InvitationResponse save(InvitationRequest request) {
        Invitation entity = InvitationMapper.toEntity(request);
        Invitation saved = repository.save(entity);

        // Send invitation email if a recipient address is present
        if (request.getEmail() != null && !request.getEmail().isBlank()) {
            sendInvitationEmail(request);
        }

        return InvitationMapper.toDto(saved);
    }

    public InvitationResponse update(UUID id, InvitationRequest request) {
        repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Invitation not found with id: " + id));
        Invitation updated = InvitationMapper.toEntity(request);
        updated.setInvitationId(id);
        return InvitationMapper.toDto(repository.save(updated));
    }

    public void deleteById(UUID id) {
        if (!repository.existsById(id)) {
            throw new ResourceNotFoundException("Invitation not found with id: " + id);
        }
        repository.deleteById(id);
    }

    private void sendInvitationEmail(InvitationRequest request) {
        try {
            String acceptLink = frontendUrl + "/events/" + request.getEventId()
                    + (request.getToken() != null ? "?invite=" + request.getToken() : "");

            StringBuilder body = new StringBuilder();
            body.append("You've been invited to an event on YoEvent!\n\n");
            body.append("Click the link below to view the event and register:\n");
            body.append(acceptLink).append("\n\n");
            if (request.getExpiresAt() != null) {
                body.append("This invitation expires on: ")
                    .append(request.getExpiresAt().toLocalDate()).append("\n\n");
            }
            body.append("If you didn't expect this invitation, you can safely ignore this email.\n\n");
            body.append("— The YoEvent Team");

            SimpleMailMessage msg = new SimpleMailMessage();
            msg.setFrom(mailFrom);
            msg.setTo(request.getEmail());
            msg.setSubject("You've been invited to an event 🎉");
            msg.setText(body.toString());
            mailSender.send(msg);
            log.info("Invitation email sent to {} for event {}", request.getEmail(), request.getEventId());
        } catch (Exception e) {
            log.error("Failed to send invitation email to {}: {}", request.getEmail(), e.getMessage());
        }
    }
}
