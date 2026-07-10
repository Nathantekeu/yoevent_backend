package com.yoevent.event_service.infrastructure.web.mapper;

import com.yoevent.event_service.infrastructure.web.dto.SponsorRequest;
import com.yoevent.event_service.infrastructure.web.dto.SponsorResponse;
import com.yoevent.event_service.infrastructure.persistence.entity.Sponsor;


public class SponsorMapper {

    public static SponsorResponse toDto(Sponsor entity) {
        if (entity == null) return null;
        SponsorResponse dto = new SponsorResponse();
        dto.setSponsorId(entity.getSponsorId());
        dto.setEventId(entity.getEvent() != null ? entity.getEvent().getEventId() : null);
        dto.setUserId(entity.getUserId());
        dto.setPackageId(entity.getSponsorshipPackage() != null ? entity.getSponsorshipPackage().getPackageId() : null);
        dto.setCompanyName(entity.getCompanyName());
        dto.setLogo(entity.getLogo());
        dto.setSponsorshipAmount(entity.getSponsorshipAmount());
        dto.setStatus(entity.getStatus());
        dto.setContactName(entity.getContactName());
        dto.setEmail(entity.getEmail());
        dto.setPhone(entity.getPhone());
        dto.setMessage(entity.getMessage());
        dto.setName(entity.getCompanyName());
        dto.setLogoUrl(entity.getLogo());
        dto.setWebsite(entity.getWebsite());
        return dto;
    }

    public static Sponsor toEntity(SponsorRequest request) {
        if (request == null) return null;
        Sponsor entity = new Sponsor();
        if (request.getEventId() != null) {
            com.yoevent.event_service.infrastructure.persistence.entity.Event related = new com.yoevent.event_service.infrastructure.persistence.entity.Event();
            related.setEventId(request.getEventId());
            entity.setEvent(related);
        }
        entity.setUserId(request.getUserId());
        if (request.getPackageId() != null) {
            com.yoevent.event_service.infrastructure.persistence.entity.SponsorshipPackage related = new com.yoevent.event_service.infrastructure.persistence.entity.SponsorshipPackage();
            related.setPackageId(request.getPackageId());
            entity.setSponsorshipPackage(related);
        }
        entity.setCompanyName(request.getCompanyName() != null ? request.getCompanyName() : request.getName());
        entity.setLogo(request.getLogo() != null ? request.getLogo() : request.getLogoUrl());
        entity.setSponsorshipAmount(request.getSponsorshipAmount());
        entity.setStatus(request.getStatus());
        entity.setContactName(request.getContactName());
        entity.setEmail(request.getEmail());
        entity.setPhone(request.getPhone());
        entity.setMessage(request.getMessage());
        entity.setWebsite(request.getWebsite());
        return entity;
    }
}