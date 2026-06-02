package com.yoevent.notification_service.application.service;

import com.yoevent.notification_service.infrastructure.web.dto.EmailCampaignRequest;
import com.yoevent.notification_service.infrastructure.web.dto.EmailCampaignResponse;
import com.yoevent.notification_service.infrastructure.persistence.entity.EmailCampaign;
import com.yoevent.notification_service.infrastructure.web.mapper.EmailCampaignMapper;
import com.yoevent.notification_service.infrastructure.persistence.repository.EmailCampaignRepository;
import com.yoevent.notification_service.infrastructure.exception.ResourceNotFoundException;
import org.springframework.stereotype.Service;
import lombok.RequiredArgsConstructor;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;



@Service
@RequiredArgsConstructor
public class EmailCampaignService {

    private final EmailCampaignRepository repository;

    public List<EmailCampaignResponse> findAll() {
        return repository.findAll().stream()
                .map(EmailCampaignMapper::toDto)
                .collect(Collectors.toList());
    }

    public EmailCampaignResponse findById(UUID id) {
        EmailCampaign entity = repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("EmailCampaign not found with id: " + id));
        return EmailCampaignMapper.toDto(entity);
    }

    public EmailCampaignResponse save(EmailCampaignRequest request) {
        EmailCampaign entity = EmailCampaignMapper.toEntity(request);
        EmailCampaign saved_entity = repository.save(entity);
        return EmailCampaignMapper.toDto(saved_entity);
    }

    public EmailCampaignResponse update(UUID id, EmailCampaignRequest request) {
        EmailCampaign existing = repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("EmailCampaign not found with id: " + id));
        
        EmailCampaign updated_entity = EmailCampaignMapper.toEntity(request);
        updated_entity.setCampaignId(id);
        // keep old created_at etc.
        
        return EmailCampaignMapper.toDto(repository.save(updated_entity));
    }

    public void deleteById(UUID id) {
        if (!repository.existsById(id)) {
            throw new ResourceNotFoundException("EmailCampaign not found with id: " + id);
        }
        repository.deleteById(id);
    }
}