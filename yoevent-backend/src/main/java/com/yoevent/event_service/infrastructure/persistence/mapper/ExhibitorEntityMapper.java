package com.yoevent.event_service.infrastructure.persistence.mapper;

import com.yoevent.event_service.domain.model.Exhibitor;

public final class ExhibitorEntityMapper {

    private ExhibitorEntityMapper() {
    }

    public static Exhibitor toDomain(com.yoevent.event_service.infrastructure.persistence.entity.Exhibitor e) {
        if (e == null) return null;
        return Exhibitor.builder()
                .exhibitorId(e.getExhibitorId())
                .tenantId(e.getTenantId())
                .userId(e.getUserId())
                .companyName(e.getCompanyName())
                .logo(e.getLogo())
                .boothNumber(e.getBoothNumber())
                .website(e.getWebsite())
                .status(e.getStatus())
                .event(e.getEvent() != null ? RelationRefs.eventDomain(e.getEvent().getEventId()) : null)
                .locationId(e.getLocationId())
                .email(e.getEmail())
                .build();
    }

    public static com.yoevent.event_service.infrastructure.persistence.entity.Exhibitor toEntity(Exhibitor d) {
        if (d == null) return null;
        return com.yoevent.event_service.infrastructure.persistence.entity.Exhibitor.builder()
                .exhibitorId(d.getExhibitorId())
                .tenantId(d.getTenantId())
                .userId(d.getUserId())
                .companyName(d.getCompanyName())
                .logo(d.getLogo())
                .boothNumber(d.getBoothNumber())
                .website(d.getWebsite())
                .status(d.getStatus())
                .event(d.getEvent() != null ? RelationRefs.eventEntity(d.getEvent().getEventId()) : null)
                .locationId(d.getLocationId())
                .email(d.getEmail())
                .build();
    }
}
