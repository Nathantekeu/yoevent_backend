package com.yoevent.notification_service.infrastructure.web.mapper;

import com.yoevent.notification_service.domain.model.Invitation;
import com.yoevent.notification_service.infrastructure.web.dto.InvitationRequest;
import com.yoevent.notification_service.infrastructure.web.dto.InvitationResponse;

public class InvitationMapper {

    public static InvitationResponse toDto(Invitation domain) {
        if (domain == null) return null;
        InvitationResponse dto = new InvitationResponse();
        dto.setInvitationId(domain.getInvitationId());
        dto.setEventId(domain.getEventId());
        dto.setSentBy(domain.getSentBy());
        dto.setEmail(domain.getEmail());
        dto.setStatus(domain.getStatus());
        dto.setToken(domain.getToken());
        dto.setExpiresAt(domain.getExpiresAt());
        dto.setTenantId(domain.getTenantId());
        return dto;
    }

    public static Invitation toDomain(InvitationRequest request) {
        if (request == null) return null;
        return Invitation.builder()
                .eventId(request.getEventId())
                .sentBy(request.getSentBy())
                .email(request.getEmail())
                .status(request.getStatus())
                .token(request.getToken())
                .expiresAt(request.getExpiresAt())
                .build();
    }
}
