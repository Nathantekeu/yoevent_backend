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
        if (entity.getOrganization() != null) {
            dto.setOrganizationId(entity.getOrganization().getId());
            dto.setCompanyName(entity.getOrganization().getName());
            dto.setName(entity.getOrganization().getName());
            dto.setLogo(entity.getOrganization().getLogo());
            dto.setLogoUrl(entity.getOrganization().getLogo());
            dto.setWebsite(entity.getOrganization().getWebsite());
        }
        dto.setSponsorshipAmount(entity.getSponsorshipAmount());
        dto.setStatus(entity.getStatus());
        dto.setContactName(entity.getContactName());
        dto.setEmail(entity.getEmail());
        dto.setPhone(entity.getPhone());
        dto.setMessage(entity.getMessage());
        dto.setTenantId(entity.getTenantId());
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
        if (request.getOrganizationId() != null) {
            com.yoevent.event_service.infrastructure.persistence.entity.Organization org = new com.yoevent.event_service.infrastructure.persistence.entity.Organization();
            org.setId(request.getOrganizationId());
            entity.setOrganization(org);
        }
        entity.setSponsorshipAmount(request.getSponsorshipAmount());
        entity.setStatus(request.getStatus());
        entity.setContactName(request.getContactName());
        entity.setEmail(request.getEmail());
        entity.setPhone(request.getPhone());
        entity.setMessage(request.getMessage());
        return entity;
    }
}