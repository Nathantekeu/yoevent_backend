package com.yoevent.notification_service.infrastructure.persistence.adapter;

import com.yoevent.notification_service.domain.model.Invitation;
import com.yoevent.notification_service.domain.port.out.InvitationRepositoryPort;
import com.yoevent.notification_service.infrastructure.persistence.repository.InvitationRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;

@Component
@RequiredArgsConstructor
public class JpaInvitationRepositoryAdapter implements InvitationRepositoryPort {

    private final InvitationRepository repository;

    @Override
    public Optional<Invitation> findById(UUID id) {
        return repository.findById(id).map(this::toDomain);
    }

    @Override
    public List<Invitation> findAll() {
        return repository.findAll().stream().map(this::toDomain).collect(Collectors.toList());
    }

    @Override
    public Invitation save(Invitation invitation) {
        return toDomain(repository.save(toEntity(invitation)));
    }

    @Override
    public void deleteById(UUID id) {
        repository.deleteById(id);
    }

    @Override
    public boolean existsById(UUID id) {
        return repository.existsById(id);
    }

    private Invitation toDomain(com.yoevent.notification_service.infrastructure.persistence.entity.Invitation e) {
        return Invitation.builder()
                .invitationId(e.getInvitationId())
                .tenantId(e.getTenantId())
                .eventId(e.getEventId())
                .sentBy(e.getSentBy())
                .email(e.getEmail())
                .status(e.getStatus())
                .token(e.getToken())
                .expiresAt(e.getExpiresAt())
                .build();
    }

    private com.yoevent.notification_service.infrastructure.persistence.entity.Invitation toEntity(Invitation d) {
        return com.yoevent.notification_service.infrastructure.persistence.entity.Invitation.builder()
                .invitationId(d.getInvitationId())
                .tenantId(d.getTenantId())
                .eventId(d.getEventId())
                .sentBy(d.getSentBy())
                .email(d.getEmail())
                .status(d.getStatus())
                .token(d.getToken())
                .expiresAt(d.getExpiresAt())
                .build();
    }
}
