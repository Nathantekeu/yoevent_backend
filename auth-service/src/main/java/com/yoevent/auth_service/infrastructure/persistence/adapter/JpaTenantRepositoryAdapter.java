package com.yoevent.auth_service.infrastructure.persistence.adapter;

import com.yoevent.auth_service.domain.model.Tenant;
import com.yoevent.auth_service.domain.port.out.TenantRepositoryPort;
import com.yoevent.auth_service.infrastructure.persistence.repository.TenantRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;

@Component
@RequiredArgsConstructor
public class JpaTenantRepositoryAdapter implements TenantRepositoryPort {

    private final TenantRepository repository;

    @Override
    public Optional<Tenant> findById(UUID id) {
        return repository.findById(id).map(this::toDomain);
    }

    @Override
    public Optional<Tenant> findBySlug(String slug) {
        return repository.findBySlug(slug).map(this::toDomain);
    }

    @Override
    public boolean existsBySlug(String slug) {
        return repository.existsBySlug(slug);
    }

    @Override
    public boolean existsById(UUID id) {
        return repository.existsById(id);
    }

    @Override
    public Tenant save(Tenant tenant) {
        return toDomain(repository.save(toEntity(tenant)));
    }

    @Override
    public void deleteById(UUID id) {
        repository.deleteById(id);
    }

    @Override
    public List<Tenant> findAll() {
        return repository.findAll().stream().map(this::toDomain).collect(Collectors.toList());
    }

    private Tenant toDomain(com.yoevent.auth_service.infrastructure.persistence.entity.Tenant e) {
        return Tenant.builder()
                .tenantId(e.getTenantId())
                .platformId(e.getPlatform() != null ? e.getPlatform().getUuid() : null)
                .subscriptionPlanId(e.getSubscriptionPlan() != null ? e.getSubscriptionPlan().getPlanId() : null)
                .subscriptionPlanName(e.getSubscriptionPlan() != null ? e.getSubscriptionPlan().getName() : null)
                .name(e.getName())
                .slug(e.getSlug())
                .logo(e.getLogoUrl())
                .bannerUrl(e.getBannerUrl())
                .industryType(e.getIndustryType())
                .type(e.getType())
                .status(e.getStatus())
                .stripeAccountId(e.getStripeAccountId())
                .stripeOnboardingComplete(e.getStripeOnboardingComplete())
                .createdAt(e.getCreatedAt())
                .description(e.getDescription())
                .websiteUrl(e.getWebsiteUrl())
                .twitterUrl(e.getTwitterUrl())
                .linkedinUrl(e.getLinkedinUrl())
                .facebookUrl(e.getFacebookUrl())
                .instagramUrl(e.getInstagramUrl())
                .primaryColor(e.getPrimaryColor())
                .secondaryColor(e.getSecondaryColor())
                .accentColor(e.getAccentColor())
                .attendeeCountStat(e.getAttendeeCountStat())
                .eventCountStat(e.getEventCountStat())
                .partnerCountStat(e.getPartnerCountStat())
                .faqsJson(e.getFaqsJson())
                .build();
    }

    private com.yoevent.auth_service.infrastructure.persistence.entity.Tenant toEntity(Tenant d) {
        com.yoevent.auth_service.infrastructure.persistence.entity.SubscriptionPlan plan = null;
        if (d.getSubscriptionPlanId() != null) {
            plan = new com.yoevent.auth_service.infrastructure.persistence.entity.SubscriptionPlan();
            plan.setPlanId(d.getSubscriptionPlanId());
        }
        return com.yoevent.auth_service.infrastructure.persistence.entity.Tenant.builder()
                .tenantId(d.getTenantId())
                .subscriptionPlan(plan)
                .name(d.getName())
                .slug(d.getSlug())
                .logoUrl(d.getLogo())
                .bannerUrl(d.getBannerUrl())
                .industryType(d.getIndustryType())
                .type(d.getType())
                .status(d.getStatus())
                .stripeAccountId(d.getStripeAccountId())
                .stripeOnboardingComplete(d.getStripeOnboardingComplete())
                .createdAt(d.getCreatedAt())
                .description(d.getDescription())
                .websiteUrl(d.getWebsiteUrl())
                .twitterUrl(d.getTwitterUrl())
                .linkedinUrl(d.getLinkedinUrl())
                .facebookUrl(d.getFacebookUrl())
                .instagramUrl(d.getInstagramUrl())
                .primaryColor(d.getPrimaryColor())
                .secondaryColor(d.getSecondaryColor())
                .accentColor(d.getAccentColor())
                .attendeeCountStat(d.getAttendeeCountStat())
                .eventCountStat(d.getEventCountStat())
                .partnerCountStat(d.getPartnerCountStat())
                .faqsJson(d.getFaqsJson())
                .build();
    }
}
