package com.yoevent.event_service.infrastructure.persistence.mapper;

import com.yoevent.event_service.domain.model.SponsorshipPackage;

public final class SponsorshipPackageEntityMapper {

    private SponsorshipPackageEntityMapper() {
    }

    public static SponsorshipPackage toDomain(com.yoevent.event_service.infrastructure.persistence.entity.SponsorshipPackage e) {
        if (e == null) return null;
        return SponsorshipPackage.builder()
                                .packageId(e.getPackageId())
                .tenantId(e.getTenantId())
                .name(e.getName())
                .price(e.getPrice())
                .benefits(e.getBenefits())
                .maxSponsors(e.getMaxSponsors())
                .applicationStart(e.getApplicationStart())
                .applicationEnd(e.getApplicationEnd())
                .event(e.getEvent() != null ? RelationRefs.eventDomain(e.getEvent().getEventId()) : null)
                .build();
    }

    public static com.yoevent.event_service.infrastructure.persistence.entity.SponsorshipPackage toEntity(SponsorshipPackage d) {
        if (d == null) return null;
        return com.yoevent.event_service.infrastructure.persistence.entity.SponsorshipPackage.builder()
                                .packageId(d.getPackageId())
                .tenantId(d.getTenantId())
                .name(d.getName())
                .price(d.getPrice())
                .benefits(d.getBenefits())
                .maxSponsors(d.getMaxSponsors())
                .applicationStart(d.getApplicationStart())
                .applicationEnd(d.getApplicationEnd())
                .event(d.getEvent() != null ? RelationRefs.eventEntity(d.getEvent().getEventId()) : null)
                .build();
    }
}
