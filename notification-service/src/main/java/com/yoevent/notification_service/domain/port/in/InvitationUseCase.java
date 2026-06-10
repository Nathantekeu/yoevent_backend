package com.yoevent.notification_service.domain.port.in;

import com.yoevent.notification_service.infrastructure.web.dto.InvitationRequest;
import com.yoevent.notification_service.infrastructure.web.dto.InvitationResponse;

import java.util.List;
import java.util.UUID;

public interface InvitationUseCase {

    List<InvitationResponse> findAll();
    InvitationResponse findById(UUID id);
    InvitationResponse save(InvitationRequest request);
    InvitationResponse update(UUID id, InvitationRequest request);
    void deleteById(UUID id);
}
