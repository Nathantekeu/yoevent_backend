package com.yoevent.notification_service.domain.port.in;

import com.yoevent.notification_service.infrastructure.web.dto.EmailCampaignRequest;
import com.yoevent.notification_service.infrastructure.web.dto.EmailCampaignResponse;

import java.util.List;
import java.util.UUID;

public interface EmailCampaignUseCase {

    List<EmailCampaignResponse> findAll();
    EmailCampaignResponse findById(UUID id);
    EmailCampaignResponse save(EmailCampaignRequest request);
    EmailCampaignResponse update(UUID id, EmailCampaignRequest request);
    void deleteById(UUID id);
}
