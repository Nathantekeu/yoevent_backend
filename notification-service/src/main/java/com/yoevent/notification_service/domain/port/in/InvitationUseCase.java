package com.yoevent.notification_service.domain.port.in;

import com.yoevent.notification_service.infrastructure.web.dto.InvitationRequest;
import com.yoevent.notification_service.infrastructure.web.dto.InvitationResponse;
import com.yoevent.notification_service.infrastructure.persistence.entity.Invitation;
import com.yoevent.notification_service.infrastructure.web.mapper.InvitationMapper;
import com.yoevent.notification_service.infrastructure.persistence.repository.InvitationRepository;
import com.yoevent.notification_service.infrastructure.exception.ResourceNotFoundException;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

/**
 * Input port (use case): InvitationUseCase.
 * Implemented by the application service InvitationService.
 */
public interface InvitationUseCase {

    List<InvitationResponse> findAll();
    InvitationResponse findById(UUID id);
    InvitationResponse save(InvitationRequest request);
    InvitationResponse update(UUID id, InvitationRequest request);
    void deleteById(UUID id);
}
