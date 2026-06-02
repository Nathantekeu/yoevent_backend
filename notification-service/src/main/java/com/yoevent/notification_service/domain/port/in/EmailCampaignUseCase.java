package com.yoevent.notification_service.domain.port.in;

import com.yoevent.notification_service.infrastructure.web.dto.EmailCampaignRequest;
import com.yoevent.notification_service.infrastructure.web.dto.EmailCampaignResponse;
import com.yoevent.notification_service.infrastructure.persistence.entity.EmailCampaign;
import com.yoevent.notification_service.infrastructure.web.mapper.EmailCampaignMapper;
import com.yoevent.notification_service.infrastructure.persistence.repository.EmailCampaignRepository;
import com.yoevent.notification_service.infrastructure.exception.ResourceNotFoundException;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

/**
 * Input port (use case): EmailCampaignUseCase.
 * Implemented by the application service EmailCampaignService.
 */
public interface EmailCampaignUseCase {

    List<EmailCampaignResponse> findAll();
    EmailCampaignResponse findById(UUID id);
    EmailCampaignResponse save(EmailCampaignRequest request);
    EmailCampaignResponse update(UUID id, EmailCampaignRequest request);
    void deleteById(UUID id);
}
