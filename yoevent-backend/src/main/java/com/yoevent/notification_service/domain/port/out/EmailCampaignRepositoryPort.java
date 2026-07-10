package com.yoevent.notification_service.domain.port.out;

import com.yoevent.notification_service.domain.model.EmailCampaign;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Output port (SPI) for EmailCampaign persistence.
 * Implemented by the infrastructure adapter (EmailCampaignRepositoryAdapter).
 */
public interface EmailCampaignRepositoryPort {

    Optional<EmailCampaign> findById(UUID id);

    List<EmailCampaign> findAll();

    EmailCampaign save(EmailCampaign entity);

    void deleteById(UUID id);

    boolean existsById(UUID id);
}
