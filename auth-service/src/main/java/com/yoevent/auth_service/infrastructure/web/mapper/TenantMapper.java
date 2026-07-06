package com.yoevent.auth_service.infrastructure.web.mapper;

import com.yoevent.auth_service.domain.model.Tenant;
import com.yoevent.auth_service.infrastructure.web.dto.TenantRequest;
import com.yoevent.auth_service.infrastructure.web.dto.TenantResponse;


public class TenantMapper {

    public static TenantResponse toResponse(Tenant domain) {
        if (domain == null) return null;
        return TenantResponse.builder()
                .tenantId(domain.getTenantId())
                .platformId(domain.getPlatformId())
                .planId(domain.getSubscriptionPlanId())
                .name(domain.getName())
                .slug(domain.getSlug())
                .logo(domain.getLogo())
                .bannerUrl(domain.getBannerUrl())
                .industryType(domain.getIndustryType())
                .type(domain.getType())
                .status(domain.getStatus())
                .stripeAccountId(domain.getStripeAccountId())
                .stripeOnboardingComplete(domain.getStripeOnboardingComplete())
                .createdAt(domain.getCreatedAt())
                .description(domain.getDescription())
                .websiteUrl(domain.getWebsiteUrl())
                .twitterUrl(domain.getTwitterUrl())
                .linkedinUrl(domain.getLinkedinUrl()) // wait, domain field name is linkedinUrl (lowercase i)
                .facebookUrl(domain.getFacebookUrl())
                .instagramUrl(domain.getInstagramUrl())
                .primaryColor(domain.getPrimaryColor())
                .secondaryColor(domain.getSecondaryColor())
                .accentColor(domain.getAccentColor())
                .attendeeCountStat(domain.getAttendeeCountStat())
                .eventCountStat(domain.getEventCountStat())
                .partnerCountStat(domain.getPartnerCountStat())
                .faqsJson(domain.getFaqsJson())
                .build();
    }

    public static Tenant toDomain(TenantRequest request) {
        if (request == null) return null;
        return Tenant.builder()
                .platformId(request.getPlatformId())
                .subscriptionPlanId(request.getPlanId())
                .name(request.getName())
                .slug(request.getSlug())
                .logo(request.getLogo())
                .bannerUrl(request.getBannerUrl())
                .industryType(request.getIndustryType())
                .type(request.getType() != null ? request.getType() : "INDIVIDUAL")
                .status(request.getStatus())
                .description(request.getDescription())
                .websiteUrl(request.getWebsiteUrl())
                .twitterUrl(request.getTwitterUrl())
                .linkedinUrl(request.getLinkedinUrl())
                .facebookUrl(request.getFacebookUrl())
                .instagramUrl(request.getInstagramUrl())
                .primaryColor(request.getPrimaryColor())
                .secondaryColor(request.getSecondaryColor())
                .accentColor(request.getAccentColor())
                .attendeeCountStat(request.getAttendeeCountStat())
                .eventCountStat(request.getEventCountStat())
                .partnerCountStat(request.getPartnerCountStat())
                .faqsJson(request.getFaqsJson())
                .build();
    }
}
