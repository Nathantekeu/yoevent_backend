package com.yoevent.event_service.infrastructure.web.mapper;

import com.yoevent.event_service.infrastructure.persistence.entity.Person;
import com.yoevent.event_service.infrastructure.web.dto.PersonRequest;
import com.yoevent.event_service.infrastructure.web.dto.PersonResponse;

public class PersonMapper {

    public static PersonResponse toDto(Person entity) {
        if (entity == null) return null;
        PersonResponse dto = new PersonResponse();
        dto.setId(entity.getId());
        dto.setTenantId(entity.getTenantId());
        dto.setFirstName(entity.getFirstName());
        dto.setLastName(entity.getLastName());
        dto.setEmail(entity.getEmail());
        dto.setPhone(entity.getPhone());
        dto.setOrganization(OrganizationMapper.toDto(entity.getOrganization()));
        dto.setJobTitle(entity.getJobTitle());
        dto.setBio(entity.getBio());
        dto.setProfilePhoto(entity.getProfilePhoto());
        dto.setCreatedAt(entity.getCreatedAt());
        dto.setUpdatedAt(entity.getUpdatedAt());
        return dto;
    }

    public static Person toEntity(PersonRequest request) {
        if (request == null) return null;
        Person entity = new Person();
        entity.setTenantId(request.getTenantId());
        entity.setFirstName(request.getFirstName());
        entity.setLastName(request.getLastName());
        entity.setEmail(request.getEmail());
        entity.setPhone(request.getPhone());
        if (request.getOrganizationId() != null) {
            com.yoevent.event_service.infrastructure.persistence.entity.Organization org = new com.yoevent.event_service.infrastructure.persistence.entity.Organization();
            org.setId(request.getOrganizationId());
            entity.setOrganization(org);
        }
        entity.setJobTitle(request.getJobTitle());
        entity.setBio(request.getBio());
        entity.setProfilePhoto(request.getProfilePhoto());
        return entity;
    }
}
