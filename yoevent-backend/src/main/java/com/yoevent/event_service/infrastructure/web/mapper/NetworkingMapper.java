package com.yoevent.event_service.infrastructure.web.mapper;

import com.yoevent.event_service.infrastructure.web.dto.NetworkingRequest;
import com.yoevent.event_service.infrastructure.web.dto.NetworkingResponse;
import com.yoevent.event_service.infrastructure.persistence.entity.Networking;


public class NetworkingMapper {

    public static NetworkingResponse toDto(Networking entity) {
        if (entity == null) return null;
        NetworkingResponse dto = new NetworkingResponse();
        dto.setConnectionId(entity.getConnectionId());
        dto.setEventId(entity.getEvent() != null ? entity.getEvent().getEventId() : null);
        dto.setUserId1(entity.getUserId1());
        dto.setUserId2(entity.getUserId2());
        dto.setStatus(entity.getStatus());
        dto.setConnectedAt(entity.getConnectedAt());
        dto.setName(entity.getName());
        dto.setEmail(entity.getEmail());
        dto.setPhone(entity.getPhone());
        dto.setRole(entity.getRole());
        dto.setSkills(entity.getSkills());
        dto.setAvailability(entity.getAvailability());
        dto.setPhotoUrl(entity.getPhotoUrl());
        dto.setTenantId(entity.getTenantId());
        dto.setLocationId(entity.getLocationId());
        return dto;
    }

    public static Networking toEntity(NetworkingRequest request) {
        if (request == null) return null;
        Networking entity = new Networking();
        if (request.getEventId() != null) {
            com.yoevent.event_service.infrastructure.persistence.entity.Event related = new com.yoevent.event_service.infrastructure.persistence.entity.Event();
            related.setEventId(request.getEventId());
            entity.setEvent(related);
        }
        entity.setUserId1(request.getUserId1());
        entity.setUserId2(request.getUserId2());
        entity.setStatus(request.getStatus());
        entity.setConnectedAt(request.getConnectedAt());
        entity.setName(request.getName());
        entity.setEmail(request.getEmail());
        entity.setPhone(request.getPhone());
        entity.setRole(request.getRole());
        entity.setSkills(request.getSkills());
        entity.setAvailability(request.getAvailability());
        entity.setPhotoUrl(request.getPhotoUrl());
        entity.setLocationId(request.getLocationId());
        return entity;
    }
}