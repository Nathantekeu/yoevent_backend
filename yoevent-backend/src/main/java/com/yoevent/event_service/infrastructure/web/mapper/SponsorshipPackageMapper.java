package com.yoevent.event_service.infrastructure.web.mapper;

import com.yoevent.event_service.infrastructure.web.dto.SponsorshipPackageRequest;
import com.yoevent.event_service.infrastructure.web.dto.SponsorshipPackageResponse;
import com.yoevent.event_service.infrastructure.persistence.entity.SponsorshipPackage;


public class SponsorshipPackageMapper {

    public static SponsorshipPackageResponse toDto(SponsorshipPackage entity) {
        if (entity == null) return null;
        SponsorshipPackageResponse dto = new SponsorshipPackageResponse();
        dto.setPackageId(entity.getPackageId());
        dto.setEventId(entity.getEvent() != null ? entity.getEvent().getEventId() : null);
        dto.setName(entity.getName());
        dto.setPrice(entity.getPrice());
        dto.setBenefits(entity.getBenefits());
        dto.setMaxSponsors(entity.getMaxSponsors());
        dto.setApplicationStart(entity.getApplicationStart());
        dto.setApplicationEnd(entity.getApplicationEnd());
        dto.setTenantId(entity.getTenantId());
        return dto;
    }

    public static SponsorshipPackage toEntity(SponsorshipPackageRequest request) {
        if (request == null) return null;
        SponsorshipPackage entity = new SponsorshipPackage();
        if (request.getEventId() != null) {
            com.yoevent.event_service.infrastructure.persistence.entity.Event related = new com.yoevent.event_service.infrastructure.persistence.entity.Event();
            related.setEventId(request.getEventId());
            entity.setEvent(related);
        }
        entity.setName(request.getName());
        entity.setPrice(request.getPrice());
        entity.setBenefits(request.getBenefits());
        entity.setMaxSponsors(request.getMaxSponsors());
        entity.setApplicationStart(request.getApplicationStart());
        entity.setApplicationEnd(request.getApplicationEnd());
        return entity;
    }
}