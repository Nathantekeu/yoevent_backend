package com.yoevent.notification_service.infrastructure.web.mapper;

import com.yoevent.notification_service.infrastructure.web.dto.InvitationRequest;
import com.yoevent.notification_service.infrastructure.web.dto.InvitationResponse;
import com.yoevent.notification_service.infrastructure.persistence.entity.Invitation;


public class InvitationMapper {

    public static InvitationResponse toDto(Invitation entity) {
        if (entity == null) return null;
        InvitationResponse dto = new InvitationResponse();
        dto.setInvitationId(entity.getInvitationId());
        dto.setEventId(entity.getEventId());
        dto.setSentBy(entity.getSentBy());
        dto.setEmail(entity.getEmail());
        dto.setStatus(entity.getStatus());
        dto.setToken(entity.getToken());
        dto.setExpiresAt(entity.getExpiresAt());
        return dto;
    }

    public static Invitation toEntity(InvitationRequest request) {
        if (request == null) return null;
        Invitation entity = new Invitation();
        entity.setEventId(request.getEventId());
        entity.setSentBy(request.getSentBy());
        entity.setEmail(request.getEmail());
        entity.setStatus(request.getStatus());
        entity.setToken(request.getToken());
        entity.setExpiresAt(request.getExpiresAt());
        return entity;
    }
}