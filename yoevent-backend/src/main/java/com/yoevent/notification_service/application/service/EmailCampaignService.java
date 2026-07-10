package com.yoevent.notification_service.application.service;

import com.yoevent.notification_service.domain.model.EmailCampaign;
import com.yoevent.notification_service.domain.port.in.EmailCampaignUseCase;
import com.yoevent.notification_service.domain.port.out.EmailCampaignRepositoryPort;
import com.yoevent.notification_service.infrastructure.exception.ResourceNotFoundException;
import com.yoevent.notification_service.infrastructure.web.dto.EmailCampaignRequest;
import com.yoevent.notification_service.infrastructure.web.dto.EmailCampaignResponse;
import com.yoevent.notification_service.infrastructure.web.mapper.EmailCampaignMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class EmailCampaignService implements EmailCampaignUseCase {

    private final EmailCampaignRepositoryPort repository;

    @Override
    public List<EmailCampaignResponse> findAll() {
        return repository.findAll().stream()
                .map(EmailCampaignMapper::toDto)
                .collect(Collectors.toList());
    }

    @Override
    public EmailCampaignResponse findById(UUID id) {
        EmailCampaign campaign = repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("EmailCampaign not found with id: " + id));
        return EmailCampaignMapper.toDto(campaign);
    }

    @Override
    public EmailCampaignResponse save(EmailCampaignRequest request) {
        EmailCampaign saved = repository.save(EmailCampaignMapper.toDomain(request));
        return EmailCampaignMapper.toDto(saved);
    }

    @Override
    public EmailCampaignResponse update(UUID id, EmailCampaignRequest request) {
        repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("EmailCampaign not found with id: " + id));
        EmailCampaign updated = EmailCampaignMapper.toDomain(request);
        updated.setCampaignId(id);
        return EmailCampaignMapper.toDto(repository.save(updated));
    }

    @Override
    public void deleteById(UUID id) {
        if (!repository.existsById(id)) {
            throw new ResourceNotFoundException("EmailCampaign not found with id: " + id);
        }
        repository.deleteById(id);
    }
}
