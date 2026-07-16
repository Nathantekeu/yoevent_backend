package com.yoevent.event_service.infrastructure.web.mapper;

import com.yoevent.event_service.infrastructure.web.dto.CertificateRequest;
import com.yoevent.event_service.infrastructure.web.dto.CertificateResponse;
import com.yoevent.event_service.infrastructure.persistence.entity.Certificate;

public class CertificateMapper {

    public static CertificateResponse toDto(Certificate entity) {
        if (entity == null) return null;
        CertificateResponse dto = new CertificateResponse();
        dto.setCertificateId(entity.getCertificateId());
        dto.setEventId(entity.getEvent() != null ? entity.getEvent().getEventId() : null);
        dto.setTenantId(entity.getTenantId());
        dto.setAttendeeId(entity.getAttendeeId());
        dto.setAttendeeName(entity.getAttendeeName());
        dto.setAttendeeEmail(entity.getAttendeeEmail());
        dto.setIssuedAt(entity.getIssuedAt());
        dto.setCertificateCode(entity.getCertificateCode());
        dto.setTemplateUrl(entity.getTemplateUrl());
        dto.setStatus(entity.getStatus());
        dto.setLocationId(entity.getLocationId());
        return dto;
    }

    public static Certificate toEntity(CertificateRequest request) {
        if (request == null) return null;
        Certificate entity = new Certificate();
        if (request.getEventId() != null) {
            com.yoevent.event_service.infrastructure.persistence.entity.Event related = new com.yoevent.event_service.infrastructure.persistence.entity.Event();
            related.setEventId(request.getEventId());
            entity.setEvent(related);
        }
        entity.setTenantId(request.getTenantId());
        entity.setAttendeeId(request.getAttendeeId());
        entity.setAttendeeName(request.getAttendeeName());
        entity.setAttendeeEmail(request.getAttendeeEmail());
        entity.setIssuedAt(request.getIssuedAt());
        entity.setTemplateUrl(request.getTemplateUrl());
        entity.setStatus(request.getStatus());
        entity.setLocationId(request.getLocationId());
        return entity;
    }
}
