package com.yoevent.event_service.infrastructure.persistence.mapper;

import com.yoevent.event_service.domain.model.Certificate;

public final class CertificateEntityMapper {

    private CertificateEntityMapper() {
    }

    public static Certificate toDomain(com.yoevent.event_service.infrastructure.persistence.entity.Certificate e) {
        if (e == null) return null;
        return Certificate.builder()
                .certificateId(e.getCertificateId())
                .tenantId(e.getTenantId())
                .attendeeId(e.getAttendeeId())
                .attendeeName(e.getAttendeeName())
                .attendeeEmail(e.getAttendeeEmail())
                .issuedAt(e.getIssuedAt())
                .certificateCode(e.getCertificateCode())
                .templateUrl(e.getTemplateUrl())
                .status(e.getStatus())
                .event(e.getEvent() != null ? RelationRefs.eventDomain(e.getEvent().getEventId()) : null)
                .locationId(e.getLocationId())
                .build();
    }

    public static com.yoevent.event_service.infrastructure.persistence.entity.Certificate toEntity(Certificate d) {
        if (d == null) return null;
        return com.yoevent.event_service.infrastructure.persistence.entity.Certificate.builder()
                .certificateId(d.getCertificateId())
                .tenantId(d.getTenantId())
                .attendeeId(d.getAttendeeId())
                .attendeeName(d.getAttendeeName())
                .attendeeEmail(d.getAttendeeEmail())
                .issuedAt(d.getIssuedAt())
                .certificateCode(d.getCertificateCode())
                .templateUrl(d.getTemplateUrl())
                .status(d.getStatus())
                .event(d.getEvent() != null ? RelationRefs.eventEntity(d.getEvent().getEventId()) : null)
                .locationId(d.getLocationId())
                .build();
    }
}
