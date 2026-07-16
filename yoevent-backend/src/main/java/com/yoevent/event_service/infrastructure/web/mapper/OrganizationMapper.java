package com.yoevent.event_service.infrastructure.web.mapper;

import com.yoevent.event_service.infrastructure.persistence.entity.Organization;
import com.yoevent.event_service.infrastructure.web.dto.OrganizationRequest;
import com.yoevent.event_service.infrastructure.web.dto.OrganizationResponse;

public class OrganizationMapper {

    public static OrganizationResponse toDto(Organization entity) {
        if (entity == null) return null;
        OrganizationResponse dto = new OrganizationResponse();
        dto.setId(entity.getId());
        dto.setTenantId(entity.getTenantId());
        dto.setName(entity.getName());
        dto.setType(entity.getType());
        dto.setWebsite(entity.getWebsite());
        dto.setLogo(entity.getLogo());
        dto.setCreatedAt(entity.getCreatedAt());
        return dto;
    }

    public static Organization toEntity(OrganizationRequest request) {
        if (request == null) return null;
        Organization entity = new Organization();
        entity.setTenantId(request.getTenantId());
        entity.setName(request.getName());
        entity.setType(request.getType());
        entity.setWebsite(request.getWebsite());
        entity.setLogo(request.getLogo());
        return entity;
    }
}
