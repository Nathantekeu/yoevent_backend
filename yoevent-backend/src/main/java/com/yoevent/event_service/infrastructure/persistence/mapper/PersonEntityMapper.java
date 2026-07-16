package com.yoevent.event_service.infrastructure.persistence.mapper;

import com.yoevent.event_service.domain.model.Person;

public final class PersonEntityMapper {

    private PersonEntityMapper() {}

    public static Person toDomain(com.yoevent.event_service.infrastructure.persistence.entity.Person entity) {
        if (entity == null) return null;
        return Person.builder()
                .tenantId(entity.getTenantId())
                .id(entity.getId())
                .firstName(entity.getFirstName())
                .lastName(entity.getLastName())
                .email(entity.getEmail())
                .phone(entity.getPhone())
                .organization(OrganizationEntityMapper.toDomain(entity.getOrganization()))
                .jobTitle(entity.getJobTitle())
                .bio(entity.getBio())
                .profilePhoto(entity.getProfilePhoto())
                .createdAt(entity.getCreatedAt())
                .updatedAt(entity.getUpdatedAt())
                .build();
    }

    public static com.yoevent.event_service.infrastructure.persistence.entity.Person toEntity(Person domain) {
        if (domain == null) return null;
        return com.yoevent.event_service.infrastructure.persistence.entity.Person.builder()
                .tenantId(domain.getTenantId())
                .id(domain.getId())
                .firstName(domain.getFirstName())
                .lastName(domain.getLastName())
                .email(domain.getEmail())
                .phone(domain.getPhone())
                .organization(OrganizationEntityMapper.toEntity(domain.getOrganization()))
                .jobTitle(domain.getJobTitle())
                .bio(domain.getBio())
                .profilePhoto(domain.getProfilePhoto())
                .createdAt(domain.getCreatedAt())
                .updatedAt(domain.getUpdatedAt())
                .build();
    }
}
