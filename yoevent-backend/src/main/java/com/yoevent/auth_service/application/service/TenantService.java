package com.yoevent.auth_service.application.service;

import com.yoevent.auth_service.domain.model.Tenant;
import com.yoevent.auth_service.domain.model.TenantSettings;
import com.yoevent.auth_service.domain.port.in.TenantUseCase;
import com.yoevent.auth_service.domain.port.out.TenantRepositoryPort;
import com.yoevent.auth_service.domain.port.out.TenantSettingsRepositoryPort;
import com.yoevent.auth_service.infrastructure.exception.BadRequestException;
import com.yoevent.auth_service.infrastructure.exception.ResourceNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;


@Service
@RequiredArgsConstructor
public class TenantService implements TenantUseCase {

    private final TenantRepositoryPort repository;
    private final TenantSettingsRepositoryPort settingsRepository;
    private final com.yoevent.auth_service.domain.port.out.SubscriptionPlanRepositoryPort subscriptionPlanRepository;
    private final PlanLimitService planLimitService;
    private final ApiKeyService apiKeyService;

    @Override
    public List<Tenant> findAll() {
        return repository.findAll();
    }

    @Override
    public Tenant findById(UUID id) {
        return repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Tenant not found with id: " + id));
    }

    @Override
    public Tenant findBySlug(String slug) {
        return repository.findBySlug(slug)
                .orElseThrow(() -> new ResourceNotFoundException("Tenant not found with slug: " + slug));
    }

    @Override
    @Transactional
    public Tenant save(Tenant tenant) {
        if (tenant.getSlug() != null && repository.existsBySlug(tenant.getSlug())) {
            throw new BadRequestException("Slug '" + tenant.getSlug() + "' is already taken");
        }
        tenant.setCreatedAt(LocalDateTime.now());
        Tenant saved = repository.save(tenant);

        settingsRepository.save(TenantSettings.builder()
                .tenantId(saved.getTenantId())
                .timezone("UTC")
                .language("en")
                .currency("USD")
                .build());

        return saved;
    }

    @Override
    public Tenant update(UUID id, Tenant tenant) {
        Tenant existing = repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Tenant not found with id: " + id));

        if (tenant.getName() != null) existing.setName(tenant.getName());
        if (tenant.getSlug() != null) existing.setSlug(tenant.getSlug());
        if (tenant.getLogo() != null) existing.setLogo(tenant.getLogo());
        if (tenant.getBannerUrl() != null) existing.setBannerUrl(tenant.getBannerUrl());
        if (tenant.getIndustryType() != null) existing.setIndustryType(tenant.getIndustryType());
        if (tenant.getType() != null) existing.setType(tenant.getType());
        if (tenant.getStatus() != null) existing.setStatus(tenant.getStatus());
        if (tenant.getDescription() != null) existing.setDescription(tenant.getDescription());
        if (tenant.getWebsiteUrl() != null) existing.setWebsiteUrl(tenant.getWebsiteUrl());
        if (tenant.getTwitterUrl() != null) existing.setTwitterUrl(tenant.getTwitterUrl());
        if (tenant.getLinkedinUrl() != null) existing.setLinkedinUrl(tenant.getLinkedinUrl());
        if (tenant.getFacebookUrl() != null) existing.setFacebookUrl(tenant.getFacebookUrl());
        if (tenant.getInstagramUrl() != null) existing.setInstagramUrl(tenant.getInstagramUrl());
        if (tenant.getPrimaryColor() != null) existing.setPrimaryColor(tenant.getPrimaryColor());
        if (tenant.getSecondaryColor() != null) existing.setSecondaryColor(tenant.getSecondaryColor());
        if (tenant.getAccentColor() != null) existing.setAccentColor(tenant.getAccentColor());
        if (tenant.getAttendeeCountStat() != null) existing.setAttendeeCountStat(tenant.getAttendeeCountStat());
        if (tenant.getEventCountStat() != null) existing.setEventCountStat(tenant.getEventCountStat());
        if (tenant.getPartnerCountStat() != null) existing.setPartnerCountStat(tenant.getPartnerCountStat());
        if (tenant.getFaqsJson() != null) existing.setFaqsJson(tenant.getFaqsJson());

        return repository.save(existing);
    }

    @Override
    public Tenant upgradeToOrganization(UUID id) {
        Tenant tenant = repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Tenant not found with id: " + id));
        if ("ORGANIZATION".equals(tenant.getType())) {
            throw new BadRequestException("Tenant is already an ORGANIZATION");
        }
        tenant.setType("ORGANIZATION");
        return repository.save(tenant);
    }

    @Override
    @Transactional
    public Tenant updatePlan(UUID id, UUID planId, String planName) {
        Tenant tenant = repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Tenant not found with id: " + id));
        if (planId != null) {
            tenant.setSubscriptionPlanId(planId);
            subscriptionPlanRepository.findById(planId).ifPresent(p -> tenant.setSubscriptionPlanName(p.getName()));
        }
        if (planName != null) {
            tenant.setSubscriptionPlanName(planName);
        }
        Tenant saved = repository.save(tenant);
        planLimitService.publishPlanChanged(saved.getTenantId());
        apiKeyService.syncPlanTierForTenant(saved.getTenantId(), saved.getSubscriptionPlanName());
        return saved;
    }

    @Override
    @Transactional
    public Tenant downgradeToFree(UUID id) {
        Tenant tenant = repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Tenant not found with id: " + id));
        
        com.yoevent.auth_service.domain.model.SubscriptionPlan freePlan = subscriptionPlanRepository.findByName("FREE")
                .orElseGet(() -> subscriptionPlanRepository.findAll().stream()
                        .filter(p -> "FREE".equalsIgnoreCase(p.getName()))
                        .findFirst()
                        .orElseThrow(() -> new ResourceNotFoundException("FREE subscription plan not found")));

        tenant.setSubscriptionPlanId(freePlan.getPlanId());
        tenant.setSubscriptionPlanName(freePlan.getName());
        Tenant saved = repository.save(tenant);
        planLimitService.publishPlanChanged(saved.getTenantId());
        apiKeyService.syncPlanTierForTenant(saved.getTenantId(), "FREE");
        return saved;
    }

    @Override
    @Transactional
    public void deleteById(UUID id) {
        if (!repository.existsById(id)) {
            throw new ResourceNotFoundException("Tenant not found with id: " + id);
        }
        repository.deleteById(id);
    }
}
