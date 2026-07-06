package com.yoevent.event_service.infrastructure.web.mapper;

import com.yoevent.event_service.infrastructure.web.dto.ExhibitorRequest;
import com.yoevent.event_service.infrastructure.web.dto.ExhibitorResponse;
import com.yoevent.event_service.infrastructure.persistence.entity.Exhibitor;


public class ExhibitorMapper {

    public static ExhibitorResponse toDto(Exhibitor entity) {
        if (entity == null) return null;
        ExhibitorResponse dto = new ExhibitorResponse();
        dto.setExhibitorId(entity.getExhibitorId());
        dto.setEventId(entity.getEvent() != null ? entity.getEvent().getEventId() : null);
        dto.setUserId(entity.getUserId());
        dto.setCompanyName(entity.getCompanyName());
        dto.setLogo(entity.getLogo());
        dto.setBoothNumber(entity.getBoothNumber());
        dto.setWebsite(entity.getWebsite());
        dto.setStatus(entity.getStatus());
        dto.setLocationId(entity.getLocationId());
        dto.setName(entity.getCompanyName());
        dto.setLogoUrl(entity.getLogo());
        dto.setEmail(entity.getEmail());
        return dto;
    }

    public static Exhibitor toEntity(ExhibitorRequest request) {
        if (request == null) return null;
        Exhibitor entity = new Exhibitor();
        if (request.getEventId() != null) {
            com.yoevent.event_service.infrastructure.persistence.entity.Event related = new com.yoevent.event_service.infrastructure.persistence.entity.Event();
            related.setEventId(request.getEventId());
            entity.setEvent(related);
        }
        entity.setUserId(request.getUserId());
        entity.setCompanyName(request.getCompanyName() != null ? request.getCompanyName() : request.getName());
        entity.setLogo(request.getLogo() != null ? request.getLogo() : request.getLogoUrl());
        entity.setBoothNumber(request.getBoothNumber());
        entity.setWebsite(request.getWebsite());
        entity.setStatus(request.getStatus());
        entity.setLocationId(request.getLocationId());
        entity.setEmail(request.getEmail());
        return entity;
    }
}