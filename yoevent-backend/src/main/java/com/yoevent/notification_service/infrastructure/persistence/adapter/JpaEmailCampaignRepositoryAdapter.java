package com.yoevent.notification_service.infrastructure.persistence.adapter;

import com.yoevent.notification_service.domain.model.EmailCampaign;
import com.yoevent.notification_service.domain.port.out.EmailCampaignRepositoryPort;
import com.yoevent.notification_service.infrastructure.persistence.repository.EmailCampaignRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;

@Component
@RequiredArgsConstructor
public class JpaEmailCampaignRepositoryAdapter implements EmailCampaignRepositoryPort {

    private final EmailCampaignRepository repository;

    @Override
    public Optional<EmailCampaign> findById(UUID id) {
        return repository.findById(id).map(this::toDomain);
    }

    @Override
    public List<EmailCampaign> findAll() {
        return repository.findAll().stream().map(this::toDomain).collect(Collectors.toList());
    }

    @Override
    public EmailCampaign save(EmailCampaign campaign) {
        return toDomain(repository.save(toEntity(campaign)));
    }

    @Override
    public void deleteById(UUID id) {
        repository.deleteById(id);
    }

    @Override
    public boolean existsById(UUID id) {
        return repository.existsById(id);
    }

    private EmailCampaign toDomain(com.yoevent.notification_service.infrastructure.persistence.entity.EmailCampaign e) {
        return EmailCampaign.builder()
                .campaignId(e.getCampaignId())
                .tenantId(e.getTenantId())
                .eventId(e.getEventId())
                .subject(e.getSubject())
                .body(e.getBody())
                .targetAudience(e.getTargetAudience())
                .scheduledAt(e.getScheduledAt())
                .status(e.getStatus())
                .build();
    }

    private com.yoevent.notification_service.infrastructure.persistence.entity.EmailCampaign toEntity(EmailCampaign d) {
        return com.yoevent.notification_service.infrastructure.persistence.entity.EmailCampaign.builder()
                .campaignId(d.getCampaignId())
                .tenantId(d.getTenantId())
                .eventId(d.getEventId())
                .subject(d.getSubject())
                .body(d.getBody())
                .targetAudience(d.getTargetAudience())
                .scheduledAt(d.getScheduledAt())
                .status(d.getStatus())
                .build();
    }
}
