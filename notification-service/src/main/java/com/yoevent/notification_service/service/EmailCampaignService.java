package com.yoevent.notification_service.service;

import com.yoevent.notification_service.dto.EmailCampaignRequest;
import com.yoevent.notification_service.dto.EmailCampaignResponse;
import com.yoevent.notification_service.entity.EmailCampaign;
import com.yoevent.notification_service.mapper.EmailCampaignMapper;
import com.yoevent.notification_service.repository.EmailCampaignRepository;
import com.yoevent.notification_service.exception.ResourceNotFoundException;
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
        EmailCampaign savedEntity = repository.save(entity);
        return EmailCampaignMapper.toDto(savedEntity);
    }

    public EmailCampaignResponse update(UUID id, EmailCampaignRequest request) {
        EmailCampaign existing = repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("EmailCampaign not found with id: " + id));
        
        EmailCampaign updatedEntity = EmailCampaignMapper.toEntity(request);
        updatedEntity.setCampaignId(id);
        // keep old created_at etc.
        
        return EmailCampaignMapper.toDto(repository.save(updatedEntity));
    }

    public void deleteById(UUID id) {
        if (!repository.existsById(id)) {
            throw new ResourceNotFoundException("EmailCampaign not found with id: " + id);
        }
        repository.deleteById(id);
    }
}
