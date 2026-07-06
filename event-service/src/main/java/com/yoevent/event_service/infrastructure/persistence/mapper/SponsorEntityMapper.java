package com.yoevent.event_service.infrastructure.persistence.mapper;

import com.yoevent.event_service.domain.model.Sponsor;

public final class SponsorEntityMapper {

    private SponsorEntityMapper() {
    }

    public static Sponsor toDomain(com.yoevent.event_service.infrastructure.persistence.entity.Sponsor e) {
        if (e == null) return null;
        return Sponsor.builder()
                .sponsorId(e.getSponsorId())
                .tenantId(e.getTenantId())
                .userId(e.getUserId())
                .companyName(e.getCompanyName())
                .logo(e.getLogo())
                .sponsorshipAmount(e.getSponsorshipAmount())
                .status(e.getStatus())
                .contactName(e.getContactName())
                .email(e.getEmail())
                .phone(e.getPhone())
                .message(e.getMessage())
                .website(e.getWebsite())
                .event(e.getEvent() != null ? RelationRefs.eventDomain(e.getEvent().getEventId()) : null)
                .sponsorshipPackage(e.getSponsorshipPackage() != null ? RelationRefs.sponsorshipPackageDomain(e.getSponsorshipPackage().getPackageId()) : null)
                .build();
    }

    public static com.yoevent.event_service.infrastructure.persistence.entity.Sponsor toEntity(Sponsor d) {
        if (d == null) return null;
        return com.yoevent.event_service.infrastructure.persistence.entity.Sponsor.builder()
                .sponsorId(d.getSponsorId())
                .tenantId(d.getTenantId())
                .userId(d.getUserId())
                .companyName(d.getCompanyName())
                .logo(d.getLogo())
                .sponsorshipAmount(d.getSponsorshipAmount())
                .status(d.getStatus())
                .contactName(d.getContactName())
                .email(d.getEmail())
                .phone(d.getPhone())
                .message(d.getMessage())
                .website(d.getWebsite())
                .event(d.getEvent() != null ? RelationRefs.eventEntity(d.getEvent().getEventId()) : null)
                .sponsorshipPackage(d.getSponsorshipPackage() != null ? RelationRefs.sponsorshipPackageEntity(d.getSponsorshipPackage().getPackageId()) : null)
                .build();
    }
}
